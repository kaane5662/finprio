package com.finprio.repository;

import com.finprio.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findFirstByUserIdOrderByCreatedAtDesc(Long userId);
    /** The user's most recent transaction that came from Plaid (manual entries have no Plaid id). */
    Optional<Transaction> findFirstByUserIdAndPlaidTransactionIdIsNotNullOrderByTransactionDateDesc(Long userId);
    Optional<Transaction> findByIdAndUserId(Long id, Long userId);
    boolean existsByUserIdAndPlaidTransactionId(Long userId, String plaidTransactionId);
    List<Transaction> findByUserIdAndTransactionDateBetweenOrderByTransactionDateAsc(Long userId, LocalDate start, LocalDate end);
    List<Transaction> findByUserIdOrderByTransactionDateDesc(Long userId);

    @Query("SELECT t FROM Transaction t LEFT JOIN t.category c " +
           "WHERE t.user.id = :userId " +
           "AND (:q IS NULL OR :q = '' OR LOWER(t.merchant) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "     OR LOWER(COALESCE(t.description, '')) LIKE LOWER(CONCAT('%', :q, '%')) " +
           "     OR LOWER(COALESCE(c.title, '')) LIKE LOWER(CONCAT('%', :q, '%'))) " +
           "AND (:categoryId IS NULL OR :categoryId = '' OR c.categoryId = :categoryId) " +
           "AND (:startDate IS NULL OR t.transactionDate >= :startDate) " +
           "AND (:endDate IS NULL OR t.transactionDate <= :endDate) " +
           "AND (:minAmount IS NULL OR t.amount >= :minAmount) " +
           "AND (:maxAmount IS NULL OR t.amount <= :maxAmount)")
    Page<Transaction> searchTransactions(
            @Param("userId") Long userId,
            @Param("q") String q,
            @Param("categoryId") String categoryId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("minAmount") Double minAmount,
            @Param("maxAmount") Double maxAmount,
            Pageable pageable
    );
}
