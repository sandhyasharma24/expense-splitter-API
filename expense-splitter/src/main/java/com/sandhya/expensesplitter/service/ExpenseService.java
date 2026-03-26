package com.sandhya.expensesplitter.service;

import com.sandhya.expensesplitter.dto.request.AddExpenseRequest;
import com.sandhya.expensesplitter.dto.response.BalanceResponse;
import com.sandhya.expensesplitter.dto.response.ExpenseResponse;
import com.sandhya.expensesplitter.entity.*;
import com.sandhya.expensesplitter.exception.BadRequestException;
import com.sandhya.expensesplitter.exception.ResourceNotFoundException;
import com.sandhya.expensesplitter.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final UserRepository userRepository;
    private final GroupService groupService;

    // WHY @Transactional:
    // This method inserts 1 Expense + N ExpenseSplit rows.
    // If the splits fail halfway through, we'd have an expense with no splits —
    // balances would be wrong. @Transactional means either ALL inserts succeed,
    // or ALL get rolled back. Atomicity.
    @Transactional
    public ExpenseResponse addExpense(Long groupId, AddExpenseRequest request, User currentUser) {
        ExpenseGroup group = groupService.findGroupOrThrow(groupId);
        groupService.assertMember(groupId, currentUser.getId());

        List<GroupMember> members = groupMemberRepository.findByGroupId(groupId);

        Expense expense = Expense.builder()
                .description(request.getDescription())
                .amount(request.getAmount())
                .paidBy(currentUser)
                .group(group)
                .splitType(request.getSplitType())
                .build();

        expenseRepository.save(expense);

        // Build splits based on type
        List<ExpenseSplit> splits = buildSplits(expense, request, members);
        expenseSplitRepository.saveAll(splits);

        return mapToResponse(expense, splits);
    }

    public List<ExpenseResponse> getGroupExpenses(Long groupId, User currentUser) {
        groupService.assertMember(groupId, currentUser.getId());
        return expenseRepository.findByGroupIdOrderByCreatedAtDesc(groupId)
                .stream()
                .map(e -> mapToResponse(e, expenseSplitRepository.findByExpenseId(e.getId())))
                .collect(Collectors.toList());
    }

    // ============================================================
    // DEBT SIMPLIFICATION ALGORITHM
    // This is the most interesting part - explain this in interviews
    //
    // Problem: In a group of N people, each person has a net balance.
    // Positive balance = others owe them money.
    // Negative balance = they owe others money.
    //
    // Naive approach: track every individual debt pair → O(N²) transactions
    // Our approach: only care about net balances → minimum transactions O(N-1)
    //
    // Algorithm (Greedy):
    // 1. Calculate net balance for each person
    // 2. Separate into creditors (positive) and debtors (negative)
    // 3. Match largest creditor with largest debtor
    // 4. Settle as much as possible, carry over the remainder
    // 5. Repeat until all balances are zero
    //
    // Example: Alice paid 300, Bob paid 0, Charlie paid 0. Total = 300.
    // Each should pay 100. So Bob owes Alice 100, Charlie owes Alice 100.
    // Without simplification: 2 transactions (already optimal here)
    //
    // Complex example: Alice→Bob 50, Bob→Charlie 30, Charlie→Alice 20
    // Net: Alice=-30, Bob=+20, Charlie=+10
    // Simplified: Alice pays Bob 20, Alice pays Charlie 10 → still 2 transactions
    // but we eliminated circular debts automatically
    // ============================================================
    public BalanceResponse getGroupBalances(Long groupId, User currentUser) {
        groupService.assertMember(groupId, currentUser.getId());

        List<GroupMember> members = groupMemberRepository.findByGroupId(groupId);

        // Step 1: Calculate net balance for every member
        // netBalance > 0 means others owe this person
        // netBalance < 0 means this person owes others
        Map<Long, BigDecimal> netBalances = new HashMap<>();
        Map<Long, String> userNames = new HashMap<>();

        for (GroupMember member : members) {
            Long userId = member.getUser().getId();
            userNames.put(userId, member.getUser().getName());

            BigDecimal owedToUser = expenseSplitRepository
                    .sumOwedToUserInGroup(groupId, userId);
            BigDecimal owedByUser = expenseSplitRepository
                    .sumOwedByUserInGroup(groupId, userId);

            netBalances.put(userId, owedToUser.subtract(owedByUser));
        }

        // Step 2: Simplify debts using greedy algorithm
        List<BalanceResponse.DebtEntry> simplifiedDebts =
                simplifyDebts(netBalances, userNames);

        // Step 3: Build response for the current user
        BigDecimal myNet = netBalances.getOrDefault(currentUser.getId(), BigDecimal.ZERO);
        BigDecimal totalOwed = expenseSplitRepository
                .sumOwedByUserInGroup(groupId, currentUser.getId());
        BigDecimal totalOwing = expenseSplitRepository
                .sumOwedToUserInGroup(groupId, currentUser.getId());

        return BalanceResponse.builder()
                .netBalance(myNet.setScale(2, RoundingMode.HALF_UP))
                .totalOwed(totalOwed.setScale(2, RoundingMode.HALF_UP))
                .totalOwing(totalOwing.setScale(2, RoundingMode.HALF_UP))
                .simplifiedDebts(simplifiedDebts)
                .build();
    }

    private List<BalanceResponse.DebtEntry> simplifyDebts(
            Map<Long, BigDecimal> netBalances,
            Map<Long, String> userNames) {

        List<BalanceResponse.DebtEntry> result = new ArrayList<>();

        // Use PriorityQueues to always process largest creditor and largest debtor first
        // creditors: people who should receive money (positive net balance)
        // debtors: people who should pay money (negative net balance)
        PriorityQueue<long[]> creditors = new PriorityQueue<>(
                (a, b) -> Long.compare(b[1], a[1])); // max-heap by amount
        PriorityQueue<long[]> debtors = new PriorityQueue<>(
                (a, b) -> Long.compare(b[1], a[1])); // max-heap by absolute amount

        // We multiply by 100 and work with longs to avoid decimal comparison issues
        for (Map.Entry<Long, BigDecimal> entry : netBalances.entrySet()) {
            long cents = entry.getValue()
                    .multiply(BigDecimal.valueOf(100))
                    .longValue();
            if (cents > 0) {
                creditors.offer(new long[]{entry.getKey(), cents});
            } else if (cents < 0) {
                debtors.offer(new long[]{entry.getKey(), -cents}); // store as positive
            }
        }

        // Greedy matching: match biggest creditor with biggest debtor
        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            long[] creditor = creditors.poll(); // person owed the most
            long[] debtor = debtors.poll();     // person who owes the most

            long settle = Math.min(creditor[1], debtor[1]);

            result.add(BalanceResponse.DebtEntry.builder()
                    .fromUserId(debtor[0])
                    .fromUserName(userNames.get(debtor[0]))
                    .toUserId(creditor[0])
                    .toUserName(userNames.get(creditor[0]))
                    .amount(BigDecimal.valueOf(settle)
                            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP))
                    .build());

            // If creditor still has remaining balance, put back
            if (creditor[1] - settle > 0) {
                creditors.offer(new long[]{creditor[0], creditor[1] - settle});
            }
            // If debtor still owes more, put back
            if (debtor[1] - settle > 0) {
                debtors.offer(new long[]{debtor[0], debtor[1] - settle});
            }
        }

        return result;
    }

    private List<ExpenseSplit> buildSplits(
            Expense expense,
            AddExpenseRequest request,
            List<GroupMember> members) {

        if (request.getSplitType() == Expense.SplitType.EQUAL) {
            // Divide total equally among all members
            BigDecimal share = expense.getAmount()
                    .divide(BigDecimal.valueOf(members.size()), 2, RoundingMode.HALF_UP);

            return members.stream()
                    .map(m -> ExpenseSplit.builder()
                            .expense(expense)
                            .user(m.getUser())
                            .amount(share)
                            .settled(m.getUser().getId()
                                    .equals(expense.getPaidBy().getId()))
                            .build())
                    .collect(Collectors.toList());

        } else {
            // CUSTOM split - validate the amounts add up to total
            if (request.getCustomSplits() == null || request.getCustomSplits().isEmpty()) {
                throw new BadRequestException(
                        "Custom splits required when splitType is CUSTOM");
            }

            BigDecimal total = request.getCustomSplits().values().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (total.compareTo(expense.getAmount()) != 0) {
                throw new BadRequestException(
                        "Custom split amounts must sum to total expense amount. " +
                        "Expected: " + expense.getAmount() + ", Got: " + total);
            }

            return request.getCustomSplits().entrySet().stream()
                    .map(entry -> {
                        User user = userRepository.findById(entry.getKey())
                                .orElseThrow(() -> new ResourceNotFoundException(
                                        "User not found: " + entry.getKey()));
                        return ExpenseSplit.builder()
                                .expense(expense)
                                .user(user)
                                .amount(entry.getValue())
                                .settled(user.getId().equals(expense.getPaidBy().getId()))
                                .build();
                    })
                    .collect(Collectors.toList());
        }
    }

    private ExpenseResponse mapToResponse(Expense expense, List<ExpenseSplit> splits) {
        List<ExpenseResponse.SplitDetail> splitDetails = splits.stream()
                .map(s -> ExpenseResponse.SplitDetail.builder()
                        .userId(s.getUser().getId())
                        .userName(s.getUser().getName())
                        .amount(s.getAmount())
                        .settled(s.isSettled())
                        .build())
                .collect(Collectors.toList());

        return ExpenseResponse.builder()
                .id(expense.getId())
                .description(expense.getDescription())
                .amount(expense.getAmount())
                .paidBy(expense.getPaidBy().getName())
                .splitType(expense.getSplitType().name())
                .createdAt(expense.getCreatedAt())
                .splits(splitDetails)
                .build();
    }
}
