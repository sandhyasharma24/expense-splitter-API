package com.sandhya.expensesplitter.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ExpenseResponse {
    private Long id;
    private String description;
    private BigDecimal amount;
    private String paidBy;
    private String splitType;
    private LocalDateTime createdAt;
    private List<SplitDetail> splits;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SplitDetail {
        private Long userId;
        private String userName;
        private BigDecimal amount;
        private boolean settled;
    }
}
