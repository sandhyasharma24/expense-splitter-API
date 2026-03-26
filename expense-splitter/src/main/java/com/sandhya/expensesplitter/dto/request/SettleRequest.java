package com.sandhya.expensesplitter.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SettleRequest {

    @NotNull
    private Long payeeId; // who you are paying

    @NotNull
    @Positive
    private BigDecimal amount;
}
