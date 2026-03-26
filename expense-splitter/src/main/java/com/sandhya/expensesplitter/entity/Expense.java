package com.sandhya.expensesplitter.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "expenses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String description;

    // WHY BigDecimal and not Double: money should NEVER use double/float
    // Double has floating-point precision errors: 0.1 + 0.2 = 0.30000000000000004
    // BigDecimal is exact. Always use it for currency.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    // The person who paid for this expense
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paid_by", nullable = false)
    private User paidBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private ExpenseGroup group;

    @Enumerated(EnumType.STRING)
    @Column(name = "split_type", nullable = false)
    private SplitType splitType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Each expense has multiple splits (one per participant)
    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ExpenseSplit> splits = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum SplitType {
        EQUAL,   // divide total equally among all members
        CUSTOM   // each member gets a specific amount
    }
}
