package com.example.musicweb.repository;

import com.example.musicweb.entity.Transaction;
import com.example.musicweb.enums.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction,Long> {
    boolean existsByTransKey(String transKey);

    Optional<Transaction> findByTransKey(String transKey);

    @Query("SELECT t FROM Transaction t WHERE t.userId = :userId AND t.status = 'FINISH' ORDER BY t.updatedAt DESC")
    List<Transaction> getAllTransFinishOfUser(@Param("userId") Long userId);

    @Query("""
        SELECT t 
        FROM Transaction t
        WHERE t.createdAt >= :startDate
          AND t.createdAt <= :endDate
          AND (:keyword IS NULL OR LOWER(t.transKey) LIKE LOWER(CONCAT('%', :keyword, '%'))
                             OR LOWER(t.userName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                             OR LOWER(t.phone) LIKE LOWER(CONCAT('%', :keyword, '%'))
                             OR LOWER(t.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:status IS NULL OR t.status = :status)
    """)
    Page<Transaction> searchTransactions(
            @Param("keyword") String keyword,
            @Param("status") TransactionStatus status,
            @Param("startDate") Long startDate,
            @Param("endDate") Long endDate,
            Pageable pageable
    );
}