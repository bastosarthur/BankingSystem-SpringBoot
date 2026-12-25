package org.example.repositories;

import jakarta.persistence.LockModeType;
import org.example.dto.responses.TransactionResponse;
import org.example.entities.Transaction;
import org.example.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    boolean existsByExternalReference(@Param("externalReference") UUID externalReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Transaction t WHERE t.id = :transactionId")
    Optional<Transaction> findByIdForUpdate(@Param("transactionId") Long transactionId);

    @Query("""
            SELECT new org.example.dto.responses.TransactionResponse(
                        t.id,
                        t.type,
                        s.accountNumber,
                        r.accountNumber,
                        t.amount,
                        t.cardNumber,
                        t.status,
                        t.createdAt,
                        t.completedAt,
                        t.paymentMethod
            )
            FROM Transaction t
            LEFT JOIN Account s
                            ON t.sender.accountNumber = s.accountNumber
            LEFT JOIN Account r
                            ON t.recipient.accountNumber = r.accountNumber
            WHERE t.id = :transactionId
            """)
    Optional<TransactionResponse> findTransactionById(@Param("transactionId") Long transactionId);

    @Query("""
            SELECT new org.example.dto.responses.TransactionResponse(
                        t.id,
                        t.type,
                        s.accountNumber,
                        r.accountNumber,
                        t.amount,
                        t.cardNumber,
                        t.status,
                        t.createdAt,
                        t.completedAt,
                        t.paymentMethod
            )
            FROM Transaction t
            LEFT JOIN Account s
                            ON t.sender.accountNumber = s.accountNumber
            LEFT JOIN Account r
                            ON t.recipient.accountNumber = r.accountNumber
            WHERE s.accountNumber = :accountNumber
            OR r.accountNumber = :accountNumber
            ORDER BY t.id DESC
            """)
    List<TransactionResponse> accountTxHistory(@Param("accountNumber") Long accountNumber);

    @Query("""
            SELECT new org.example.dto.responses.TransactionResponse(
                        t.id,
                        t.type,
                        s.accountNumber,
                        r.accountNumber,
                        t.amount,
                        t.cardNumber,
                        t.status,
                        t.createdAt,
                        t.completedAt,
                        t.paymentMethod
            )
            FROM Transaction t
            LEFT JOIN Account s
                            ON t.sender.accountNumber = s.accountNumber
            LEFT JOIN Account r
                            ON t.recipient.accountNumber = r.accountNumber
            WHERE (s.accountNumber = :accountNumber OR r.accountNumber = :accountNumber)
            AND (t.createdAt >= :startOfDay AND t.createdAt < :startOfNextDay)
            ORDER BY t.id DESC
            """)
    List<TransactionResponse> accountTxByDate(
            @Param("accountNumber") Long accountNumber,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("startOfNextDay") LocalDateTime startOfNextDay);

    @Query("""
            SELECT new org.example.dto.responses.TransactionResponse(
                        t.id,
                        t.type,
                        s.accountNumber,
                        r.accountNumber,
                        t.amount,
                        t.cardNumber,
                        t.status,
                        t.createdAt,
                        t.completedAt,
                        t.paymentMethod
            )
            FROM Transaction t
            LEFT JOIN Account s
                            ON t.sender.accountNumber = s.accountNumber
            LEFT JOIN Account r
                            ON t.recipient.accountNumber = r.accountNumber
            WHERE (s.accountNumber = :accountNumber OR r.accountNumber = :accountNumber)
            AND t.type = :type
            ORDER BY t.id DESC
            """)
    List<TransactionResponse> accountTxByType(
            @Param("accountNumber") Long accountNumber,
            @Param("type") TransactionType type);

}
