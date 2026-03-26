package com.sandhya.expensesplitter.repository;

import com.sandhya.expensesplitter.entity.ExpenseGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<ExpenseGroup, Long> {

    // Find all groups a user belongs to (as a member)
    @Query("SELECT gm.group FROM GroupMember gm WHERE gm.user.id = :userId")
    List<ExpenseGroup> findGroupsByUserId(Long userId);
}
