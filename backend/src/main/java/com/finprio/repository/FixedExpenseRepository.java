package com.finprio.repository;

import com.finprio.model.FixedExpense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FixedExpenseRepository extends JpaRepository<FixedExpense, Long> {
    List<FixedExpense> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<FixedExpense> findByUserIdAndActiveTrueOrderByCreatedAtDesc(Long userId);
    Optional<FixedExpense> findByIdAndUserId(Long id, Long userId);
    boolean existsByUserIdAndTitleIgnoreCase(Long userId, String title);
}
