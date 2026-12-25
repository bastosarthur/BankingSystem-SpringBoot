package org.example.services;

import org.example.dto.requests.*;
import org.example.dto.responses.*;
import org.example.enums.*;
import org.example.exceptions.*;
import org.example.repositories.*;
import org.example.entities.*;
import org.example.utility.RecipientIdentifier;
import org.example.utility.TransferRequestUtils;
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
                    AuditLogs.failure(null, accountNumber.toString(), request.amount(),
                    TransactionType.DEPOSIT, FailureReason.RECIPIENT_ACCOUNT_NOT_FOUND));
            throw new ResourceNotFoundException(ErrorMessages.ACCOUNT_NOT_FOUND);
        }
        if (account.getStatus() == AccountStatus.FROZEN) {
            logRepository.save(
                    AuditLogs.failure(null, accountNumber.toString(), request.amount(),
                            TransactionType.DEPOSIT, FailureReason.ACCOUNT_FROZEN));
            throw new InvalidAccountStatusException(ErrorMessages.ACCOUNT_FROZEN);
        }
        Transaction transaction = new Transaction(
                TransactionType.DEPOSIT, null, account, request.amount(),
                TransactionStatus.PENDING);
        account.setBalance(account.getBalance().add(request.amount()));
        transaction.setStatus(TransactionStatus.APPROVED);
        transaction.setCompletedAt(LocalDateTime.now());
        transactionRep.save(transaction);
        logRepository.save(AuditLogs.success(transaction, null, null));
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
            logRepository.save(AuditLogs.failure(accountNumber.toString(), null, request.amount(),
                    TransactionType.WITHDRAW, FailureReason.SENDER_ACCOUNT_NOT_FOUND));
            throw new ResourceNotFoundException(ErrorMessages.ACCOUNT_NOT_FOUND);
        }
        if (account.getStatus() == AccountStatus.FROZEN) {
            logRepository.save(
                    AuditLogs.failure(accountNumber.toString(), null, request.amount(),
                            TransactionType.WITHDRAW, FailureReason.ACCOUNT_FROZEN));
            throw new InvalidAccountStatusException(ErrorMessages.ACCOUNT_FROZEN);
        }
        Transaction transaction = new Transaction(
                TransactionType.WITHDRAW, account, null, request.amount(),
                TransactionStatus.PENDING);
        if (account.getBalance().compareTo(request.amount()) < 0) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRep.save(transaction);
            logRepository.save(AuditLogs.failure(
                    transaction, null, FailureReason.INSUFFICIENT_BALANCE, null));
            throw new InsufficientBalanceException();
        }
        account.setBalance(account.getBalance().subtract(request.amount()));
        transaction.setStatus(TransactionStatus.APPROVED);
        transaction.setCompletedAt(LocalDateTime.now());
        transactionRep.save(transaction);
        logRepository.save(AuditLogs.success(transaction, null, null));
        ledgerRep.save(FinancialLedger.newEntry(transaction));

        return new TransactionResponse(transaction);
    }

    @Transactional(noRollbackFor = {
            ResourceNotFoundException.class,
            RecipientNotFoundException.class,
            InsufficientBalanceException.class
            })
    public TransactionResponse transfer(Long senderAccount, TransferRequest request) {

        Account sender = accountRep.findByIdForUpdate(senderAccount)
                .orElse(null);
        RecipientIdentifier identifier = TransferRequestUtils.extractRecipient(request);
        if (sender == null) {
            logRepository.save(
                    AuditLogs.failure(senderAccount.toString(), identifier.getValue(),
                            request.amount(), TransactionType.TRANSFER, FailureReason.SENDER_ACCOUNT_NOT_FOUND));
            throw new ResourceNotFoundException(ErrorMessages.ACCOUNT_NOT_FOUND);
        }
        Account recipient = switch (identifier.type()) {
            case ACCOUNT_NUMBER -> accountRep.findByIdForUpdate(request.recipientAccount()).orElse(null);
            case PHONE          -> accountRep.findByEmailOrPhoneForUpdate(request.recipientPhone()).orElse(null);
            case EMAIL          -> accountRep.findByEmailOrPhoneForUpdate(request.recipientEmail()).orElse(null);
            case DOCUMENT       -> accountRep.findByCpfOrCnpjForUpdate(request.recipientDocument()).orElse(null);
        };
        Transaction transaction = new Transaction(TransactionType.TRANSFER, sender, null,
                request.amount(), TransactionStatus.PENDING);
        if (recipient == null) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRep.save(transaction);
            logRepository.save(
                    AuditLogs.failure(sender.getAccountNumber().toString(), identifier.getValue(),
                            request.amount(), TransactionType.TRANSFER, FailureReason.RECIPIENT_ACCOUNT_NOT_FOUND));
            throw new RecipientNotFoundException();
        }
        transaction.setRecipient(recipient);
        if (sender.getBalance().compareTo(request.amount()) < 0) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRep.save(transaction);
            logRepository.save(
                    AuditLogs.failure(
                            transaction, null, FailureReason.INSUFFICIENT_BALANCE, null));
            throw new InsufficientBalanceException();
        }
        sender.setBalance(sender.getBalance().subtract(request.amount()));
        recipient.setBalance(recipient.getBalance().add(request.amount()));
        transaction.setStatus(TransactionStatus.APPROVED);
        transaction.setCompletedAt(LocalDateTime.now());
        transactionRep.save(transaction);
        ledgerRep.save(FinancialLedger.newEntry(transaction));
        logRepository.save(AuditLogs.success(transaction, null, null));

        return new TransactionResponse(transaction);
    }

    @Transactional(noRollbackFor = {
            UnauthorizedCardPaymentException.class,
            ResourceAlreadyRegisteredException.class,
            InvalidAccountStatusException.class})
    public TransactionResponse newCardPayment(Long recipientAccount, CardPayment request) {

        if (transactionRep.existsByExternalReference(request.externalReference())) {
            logRepository.save(AuditLogs.failure(request.cardNumber(), recipientAccount.toString(), request.amount(),
                    TransactionType.CARD_PAYMENT, FailureReason.DUPLICATED, request.externalReference()));
            throw new ResourceAlreadyRegisteredException(ErrorMessages.DUPLICATED_PAYMENT_REQUEST);
        }

        Account sender = accountRep.findByCardNumberForUpdate(request.cardNumber())
                .orElse(null);
        if (sender == null) {
            logRepository.save(AuditLogs.failure(
                    request.cardNumber(), recipientAccount.toString(), request.amount(),
                    TransactionType.CARD_PAYMENT, FailureReason.SENDER_ACCOUNT_NOT_FOUND, request.externalReference()));
            throw new UnauthorizedCardPaymentException();
        }
        if (AccountStatus.FROZEN.equals(sender.getStatus())) {
            logRepository.save(AuditLogs.failure(
                    request.cardNumber(), recipientAccount.toString(), request.amount(),
                    TransactionType.CARD_PAYMENT, FailureReason.ACCOUNT_FROZEN, request.externalReference()));
            throw new InvalidAccountStatusException(ErrorMessages.ACCOUNT_FROZEN);
        }
        Transaction transaction = new Transaction(TransactionType.CARD_PAYMENT, sender, null,
                request.amount(), TransactionStatus.FAILED, PaymentMethod.CARD, request.externalReference());
        Account recipient = accountRep.findByIdForUpdate(recipientAccount)
                .orElse(null);
        if (recipient == null) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRep.save(transaction);
            logRepository.save(AuditLogs.failure(transaction, null,
                    FailureReason.RECIPIENT_ACCOUNT_NOT_FOUND, request.externalReference()));
            throw new UnauthorizedCardPaymentException();
        }
        transaction.setRecipient(recipient);
        if (AccountStatus.FROZEN.equals(recipient.getStatus())) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRep.save(transaction);
            logRepository.save(AuditLogs.failure(
                    transaction, null, FailureReason.ACCOUNT_FROZEN, request.externalReference()));
            throw new UnauthorizedCardPaymentException();
        }
        if (sender.getBalance().compareTo(request.amount()) < 0) {
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRep.save(transaction);
            logRepository.save(AuditLogs.failure(
                    transaction, null,
                    FailureReason.INSUFFICIENT_BALANCE, request.externalReference()));
            throw new UnauthorizedCardPaymentException();
        }
        sender.setBalance(sender.getBalance().subtract(request.amount()));
        recipient.setBalance(recipient.getBalance().add(request.amount()));
        transaction.setStatus(TransactionStatus.APPROVED);
        transactionRep.save(transaction);
        logRepository.save(AuditLogs.success(transaction, null, request.externalReference()));
        ledgerRep.save(FinancialLedger.newEntry(transaction));

        return new TransactionResponse(transaction);
    }

}
