package org.example.daos;

import org.example.entities.Transaction;
import org.hibernate.Session;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.time.LocalDateTime;

import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;


@Repository
public class TransactionDAO {

    @PostConstruct
    public void initialize() {
        System.out.println("TransactionDAO initialized successfully");
    }

    public int persistTransaction(Session session, Transaction BankTransaction) {
        session.persist(BankTransaction);
        return BankTransaction.getId();
    }

    public Transaction findTransaction(Session session, int accountNumber, int transactionId) {
        return session.createQuery("""
                        FROM Transaction
                        WHERE
                        (
                        sender.accountNumber = :accountNumber
                        OR recipient.accountNumber = :accountNumber
                        )
                        AND id = :transactionId
                        """, Transaction.class)
                        .setParameter("accountNumber", accountNumber)
                        .setParameter("transactionId", transactionId)
                        .getSingleResultOrNull();
    }

    public List<Transaction> findAccountTransactions(Session session, int accountNumber) {
        return session.createQuery("""
                        FROM Transaction
                        WHERE sender.accountNumber = :accountNumber
                        OR recipient.accountNumber = :accountNumber
                        ORDER BY transactionDate DESC
                        """, Transaction.class)
                        .setParameter("accountNumber", accountNumber)
                        .getResultList();
    }

    public int updateRecipient(Session session, int recipientAccount, BigDecimal amount) {
        return session.createMutationQuery("""
                UPDATE Account
                SET balance = balance + :amount
                WHERE accountNumber = :account"""
                )
                .setParameter("amount", amount)
                .setParameter("account", recipientAccount)
                .executeUpdate();
    }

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
}
