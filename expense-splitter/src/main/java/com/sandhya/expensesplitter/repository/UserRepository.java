package com.sandhya.expensesplitter.repository;

import com.sandhya.expensesplitter.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// WHY JpaRepository: gives us save(), findById(), findAll(), delete() for free
// We only define queries that JPA can't figure out automatically
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
