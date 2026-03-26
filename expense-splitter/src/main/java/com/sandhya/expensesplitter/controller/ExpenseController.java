package com.sandhya.expensesplitter.controller;

import com.sandhya.expensesplitter.dto.request.AddExpenseRequest;
import com.sandhya.expensesplitter.dto.response.ApiResponse;
import com.sandhya.expensesplitter.dto.response.BalanceResponse;
import com.sandhya.expensesplitter.dto.response.ExpenseResponse;
import com.sandhya.expensesplitter.entity.User;
import com.sandhya.expensesplitter.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}")
@RequiredArgsConstructor
@Tag(name = "Expenses", description = "Add expenses and view balances")
@SecurityRequirement(name = "bearerAuth")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping("/expenses")
    @Operation(summary = "Add an expense to a group")
    public ResponseEntity<ApiResponse<ExpenseResponse>> addExpense(
            @PathVariable Long groupId,
            @Valid @RequestBody AddExpenseRequest request,
            @AuthenticationPrincipal User currentUser) {
        ExpenseResponse expense = expenseService.addExpense(groupId, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Expense added", expense));
    }

    @GetMapping("/expenses")
    @Operation(summary = "Get all expenses in a group")
    public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getExpenses(
            @PathVariable Long groupId,
            @AuthenticationPrincipal User currentUser) {
        List<ExpenseResponse> expenses = expenseService.getGroupExpenses(groupId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Expenses fetched", expenses));
    }

    @GetMapping("/balances")
    @Operation(summary = "Get balances and simplified debt list for a group")
    public ResponseEntity<ApiResponse<BalanceResponse>> getBalances(
            @PathVariable Long groupId,
            @AuthenticationPrincipal User currentUser) {
        BalanceResponse balances = expenseService.getGroupBalances(groupId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Balances calculated", balances));
    }
}
