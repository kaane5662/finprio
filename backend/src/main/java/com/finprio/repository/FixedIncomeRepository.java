package com.finprio.repository;

import com.finprio.model.FixedIncome;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FixedIncomeRepository extends JpaRepository<FixedIncome, Long> {
    List<FixedIncome> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<FixedIncome> findByUserIdAndActiveTrueOrderByCreatedAtDesc(Long userId);
    Optional<FixedIncome> findByIdAndUserId(Long id, Long userId);
}
