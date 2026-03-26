package com.sandhya.expensesplitter.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

// This records: "for expense X, user Y owes Z amount"
@Entity
@Table(name = "expense_splits")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ExpenseSplit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_id", nullable = false)
    private Expense expense;

    // The user who owes this portion
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    // Whether this person has settled their share
    @Column(nullable = false)
    private boolean settled = false;
}
