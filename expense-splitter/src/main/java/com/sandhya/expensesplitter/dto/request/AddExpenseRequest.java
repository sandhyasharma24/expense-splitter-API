package com.sandhya.expensesplitter.dto.request;

import com.sandhya.expensesplitter.entity.Expense.SplitType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class AddExpenseRequest {

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    @NotNull(message = "Split type is required")
    private SplitType splitType;

    // Only required when splitType = CUSTOM
    // Key = userId, Value = their share amount
    // Example: {1: 300.00, 2: 200.00, 3: 500.00}
    private Map<Long, BigDecimal> customSplits;
}
