package com.sandhya.expensesplitter.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BalanceResponse {

    // Net balance: positive = others owe you, negative = you owe others
    private BigDecimal netBalance;
    private BigDecimal totalOwed;     // you owe this to others
    private BigDecimal totalOwing;    // others owe this to you

    // The simplified debt list — minimum transactions to settle everything
    private List<DebtEntry> simplifiedDebts;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DebtEntry {
        private Long fromUserId;
        private String fromUserName;
        private Long toUserId;
        private String toUserName;
        private BigDecimal amount;
    }
}
