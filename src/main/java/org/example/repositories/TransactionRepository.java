package org.example.repositories;

import org.example.dto.responses.TransactionResponse;
import org.example.entities.Transaction;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {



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

    /*

    public List<Transaction> findAccountTransactionsByDate(Session session, int accountNumber, LocalDate date) {

        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return session.createQuery("""
                        FROM Transaction
                        WHERE
                        (
                            sender.accountNumber = :accountNumber
                            OR recipient.accountNumber = :accountNumber
                        )
                        AND transactionDate >= :start
                        AND transactionDate < :end
                        ORDER BY transactionDate DESC
                        """, Transaction.class)
                        .setParameter("accountNumber", accountNumber)
                        .setParameter("start", start)
                        .setParameter("end", end)
                        .getResultList();
    }

    public List<Transaction> depositTransactions(Session session, int accountNumber) {
        return session.createQuery("""
                        FROM Transaction
                        WHERE type = 'deposit'
                        AND recipient.accountNumber = :account_number
                        ORDER BY transactionDate DESC
                        """, Transaction.class)
                .setParameter("account_number", accountNumber)
                .getResultList();
    }

    public List<Transaction> withdrawTransactions(Session session, int accountNumber) {
        return session.createQuery("""
                        FROM Transaction
                        WHERE type = 'withdraw'
                        AND sender.accountNumber = :account_number
                        ORDER BY transactionDate DESC
                        """, Transaction.class)
                .setParameter("account_number", accountNumber)
                .getResultList();
    }

     */
}
