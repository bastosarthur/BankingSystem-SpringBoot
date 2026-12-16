package org.example.services;

import org.example.dto.requests.*;
import org.example.dto.responses.*;
import org.example.enums.*;
import org.example.exceptions.*;
import org.example.repositories.*;
import org.example.entities.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;

import java.time.LocalDateTime;

@Service
public class TransactionService {

    private final AccountRepository accountRep;
    private final AccountCredentialsRepository credentialsRep;
    private final TransactionRepository transactionRep;
    private final AuditLogsRepository logRepository;

    public TransactionService(
            AccountRepository accountRep, AccountCredentialsRepository credentialsRep,
            TransactionRepository transactionRep, AuditLogsRepository logRepository) {
        this.accountRep = accountRep;
        this.credentialsRep = credentialsRep;
        this.transactionRep = transactionRep;
        this.logRepository = logRepository;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("TransactionService has been initialized successfully.");
    }

    @Transactional(noRollbackFor = ResourceNotFoundException.class)
    public TransactionResponse deposit(Long accountNumber, DepositRequest request) {

        Account account = accountRep.findByIdForUpdate(accountNumber)
                .orElse(null);
        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT, null, account, request.getAmount(),
                TransactionStatus.PENDING);
        if (account == null) {
            logRepository.save(
                    AuditLogs.failure(null, accountNumber, request.getAmount(),
                    TransactionType.DEPOSIT, FailureReason.RECIPIENT_ACCOUNT_NOT_FOUND));
            throw new ResourceNotFoundException(ErrorMessages.ACCOUNT_NOT_FOUND);
        }
        account.setBalance(account.getBalance().add(request.getAmount()));
        transaction.setStatus(TransactionStatus.APPROVED);
        transaction.setCompletedAt(LocalDateTime.now());
        transactionRep.save(transaction);
        logRepository.save(AuditLogs.success(transaction, null));

        return new TransactionResponse(transaction);
    }
    /*

    public int withdraw(int accountNumber, BigDecimal amount) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            org.hibernate.Transaction transaction = session.beginTransaction();
            try {
                Account managedAccount = accDAO.findAccount(session, accountNumber);
                if (managedAccount == null) {
                    throw new AccountNotFoundException("Account not found.");
                }
                if (managedAccount.getBalance().compareTo(amount) < 0) {
                    throw new InsufficientBalanceException("Insufficient balance");
                }
                managedAccount.setBalance(managedAccount.getBalance().subtract(amount));
                Transaction BankTransaction = new Transaction("withdraw", managedAccount,
                        null, amount, true);
                int transactionId = transactionDAO.persistTransaction(session, BankTransaction);

                transaction.commit();
                return transactionId;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    public int transfer(int senderAccount, int recipientAccount, BigDecimal amount) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            org.hibernate.Transaction transaction = session.beginTransaction();
            try {
                if (senderAccount == recipientAccount) {
                    throw new SameAccountTransferException("Transfer to the same account.");
                }
                Account managedSender = accDAO.findAccount(session, senderAccount);
                if (managedSender == null) {
                    throw new AccountNotFoundException("Sender account not found.");
                }
                if (managedSender.getBalance().compareTo(amount) < 0) {
                    throw new InsufficientBalanceException("Insufficient balance.");
                }
                managedSender.setBalance(managedSender.getBalance().subtract(amount));
                int successReceiver = transactionDAO.updateRecipient(session, recipientAccount, amount);
                if (successReceiver != 1) {
                    throw new RecipientNotFoundException("Recipient account not found.");
                }
                Account receiver = session.getReference(Account.class, recipientAccount);
                Transaction newTransaction = new Transaction("transfer", managedSender, receiver,
                        amount, true);
                int transactionId = transactionDAO.persistTransaction(session, newTransaction);

                transaction.commit();
                return transactionId;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

     */
}
