package org.example.repositories;

import org.example.entities.Transaction;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;


@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {





    /*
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

     */
}
