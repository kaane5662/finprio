package com.finprio.repository;

import com.finprio.model.UserCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserCategoryRepository extends JpaRepository<UserCategory, Long> {
    List<UserCategory> findByUserIdOrderByPriorityAscCreatedAtDesc(Long userId);
    List<UserCategory> findByUserIdAndActiveTrueOrderByPriorityAsc(Long userId);
    Optional<UserCategory> findByIdAndUserId(Long id, Long userId);
    Optional<UserCategory> findByUserIdAndCategoryCategoryId(Long userId, String categoryId);
    Optional<UserCategory> findByUserIdAndCategoryId(Long userId, Long categoryDbId);
}
