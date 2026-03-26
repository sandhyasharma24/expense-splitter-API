package com.sandhya.expensesplitter.repository;

import com.sandhya.expensesplitter.entity.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, Long> {

    List<ExpenseSplit> findByExpenseId(Long expenseId);

    // Get all unsettled splits for a user in a group
    // This is used to calculate how much user owes in total
    @Query("SELECT es FROM ExpenseSplit es " +
           "JOIN es.expense e " +
           "WHERE e.group.id = :groupId AND es.user.id = :userId AND es.settled = false")
    List<ExpenseSplit> findUnsettledByGroupAndUser(Long groupId, Long userId);

    // Sum of what a user owes in a group (unsettled)
    @Query("SELECT COALESCE(SUM(es.amount), 0) FROM ExpenseSplit es " +
           "JOIN es.expense e " +
           "WHERE e.group.id = :groupId AND es.user.id = :userId AND es.settled = false " +
           "AND e.paidBy.id != :userId")
    BigDecimal sumOwedByUserInGroup(Long groupId, Long userId);

    // Sum of what others owe to a user (user paid, others haven't settled)
    @Query("SELECT COALESCE(SUM(es.amount), 0) FROM ExpenseSplit es " +
           "JOIN es.expense e " +
           "WHERE e.group.id = :groupId AND e.paidBy.id = :userId " +
           "AND es.user.id != :userId AND es.settled = false")
    BigDecimal sumOwedToUserInGroup(Long groupId, Long userId);
}
