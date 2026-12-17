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

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransactionService {

    private final AccountRepository accountRep;
    private final AccountCredentialsRepository credentialsRep;
    private final TransactionRepository transactionRep;
    private final AuditLogsRepository logRepository;
    private final LedgerRepository ledgerRep;

    public TransactionService(
            AccountRepository accountRep, AccountCredentialsRepository credentialsRep,
            TransactionRepository transactionRep, AuditLogsRepository logRepository,
            LedgerRepository ledgerRep) {
        this.accountRep = accountRep;
        this.credentialsRep = credentialsRep;
        this.transactionRep = transactionRep;
        this.logRepository = logRepository;
        this.ledgerRep = ledgerRep;
    }

    @PostConstruct
    public void initialize() {
        System.out.println("TransactionService has been initialized successfully.");
    }

    @Transactional(noRollbackFor = {
            ResourceNotFoundException.class,
            InvalidAccountStatusException.class})
    public TransactionResponse deposit(Long accountNumber, DepositRequest request) {

        Account account = accountRep.findByIdForUpdate(accountNumber)
                .orElse(null);
        if (account == null) {
            logRepository.save(
                    AuditLogs.failure(null, accountNumber, request.getAmount(),
                    TransactionType.DEPOSIT, FailureReason.RECIPIENT_ACCOUNT_NOT_FOUND));
            throw new ResourceNotFoundException(ErrorMessages.ACCOUNT_NOT_FOUND);
        }
        if (account.getStatus() == AccountStatus.FROZEN) {
            logRepository.save(
                    AuditLogs.failure(null, accountNumber, request.getAmount(),
                            TransactionType.DEPOSIT, FailureReason.ACCOUNT_FROZEN));
            throw new InvalidAccountStatusException(ErrorMessages.ACCOUNT_FROZEN);
        }
        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT, null, account, request.getAmount(),
                TransactionStatus.PENDING);
        account.setBalance(account.getBalance().add(request.getAmount()));
        transaction.setStatus(TransactionStatus.APPROVED);
        transaction.setCompletedAt(LocalDateTime.now());
        transactionRep.save(transaction);
        logRepository.save(AuditLogs.success(transaction, null));
        ledgerRep.save(FinancialLedger.newEntry(transaction));

        return new TransactionResponse(transaction);
    }

    @Transactional(noRollbackFor = {
            InsufficientBalanceException.class,
            ResourceNotFoundException.class,
            InvalidAccountStatusException.class})
    public TransactionResponse withdraw(Long accountNumber, WithdrawRequest request) {

        Account account = accountRep.findByIdForUpdate(accountNumber)
                .orElse(null);
        if (account == null) {
            logRepository.save(AuditLogs.failure(accountNumber, null, request.getAmount(),
                    TransactionType.WITHDRAW, FailureReason.SENDER_ACCOUNT_NOT_FOUND));
            throw new ResourceNotFoundException(ErrorMessages.ACCOUNT_NOT_FOUND);
        }
        if (account.getStatus() == AccountStatus.FROZEN) {
            logRepository.save(
                    AuditLogs.failure(accountNumber, null, request.getAmount(),
                            TransactionType.WITHDRAW, FailureReason.ACCOUNT_FROZEN));
            throw new InvalidAccountStatusException(ErrorMessages.ACCOUNT_FROZEN);
        }
        Transaction transaction = new Transaction(
                TransactionType.WITHDRAW, account, null, request.getAmount(),
                TransactionStatus.PENDING);
        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRep.save(transaction);
            logRepository.save(AuditLogs.failure(transaction, null, FailureReason.INSUFFICIENT_BALANCE));
            throw new InsufficientBalanceException();
        }
        account.setBalance(account.getBalance().subtract(request.getAmount()));
        transaction.setStatus(TransactionStatus.APPROVED);
        transaction.setCompletedAt(LocalDateTime.now());
        transactionRep.save(transaction);
        logRepository.save(AuditLogs.success(transaction, null));
        ledgerRep.save(FinancialLedger.newEntry(transaction));

        return new TransactionResponse(transaction);
    }
    /*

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
