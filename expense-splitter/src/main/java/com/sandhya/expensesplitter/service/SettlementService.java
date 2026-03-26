package com.sandhya.expensesplitter.service;

import com.sandhya.expensesplitter.dto.request.SettleRequest;
import com.sandhya.expensesplitter.entity.*;
import com.sandhya.expensesplitter.exception.ResourceNotFoundException;
import com.sandhya.expensesplitter.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final UserRepository userRepository;
    private final GroupService groupService;

    @Transactional
    public Settlement settle(Long groupId, SettleRequest request, User currentUser) {
        groupService.findGroupOrThrow(groupId);
        groupService.assertMember(groupId, currentUser.getId());

        User payee = userRepository.findById(request.getPayeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found: " + request.getPayeeId()));

        ExpenseGroup group = groupService.findGroupOrThrow(groupId);

        // Mark all relevant unsettled splits as settled
        List<ExpenseSplit> unsettledSplits =
                expenseSplitRepository.findUnsettledByGroupAndUser(
                        groupId, currentUser.getId());

        unsettledSplits.forEach(split -> split.setSettled(true));
        expenseSplitRepository.saveAll(unsettledSplits);

        // Record the settlement transaction
        Settlement settlement = Settlement.builder()
                .payer(currentUser)
                .payee(payee)
                .group(group)
                .amount(request.getAmount())
                .build();

        return settlementRepository.save(settlement);
    }

    public List<Settlement> getGroupSettlements(Long groupId, User currentUser) {
        groupService.assertMember(groupId, currentUser.getId());
        return settlementRepository.findByGroupIdOrderBySettledAtDesc(groupId);
    }
}
