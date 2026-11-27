package com.finprio.repository;

import com.finprio.model.SavingGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavingGoalRepository extends JpaRepository<SavingGoal, Long> {
    List<SavingGoal> findByUserIdOrderByPriorityAscExpectedDateAsc(Long userId);
    List<SavingGoal> findByUserIdAndActiveTrueOrderByPriorityAscExpectedDateAsc(Long userId);
    Optional<SavingGoal> findByIdAndUserId(Long id, Long userId);
}
