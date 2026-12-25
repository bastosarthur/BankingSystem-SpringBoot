package org.example.services;


import org.example.dto.requests.AddPaymentRequest;
import org.example.dto.requests.ConfirmPayRequest;
import org.example.dto.requests.NewPaymentRequest;
import org.example.dto.responses.PaymentRequestResponse;
import org.example.entities.*;
import org.example.enums.*;
import org.example.exceptions.*;
import org.example.repositories.*;
import org.example.utility.PaymentCodeGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentRequestService {

    private final AccountRepository accountRep;
    private final AccountCredentialsRepository credentialsRep;
    private final TransactionRepository transactionRep;
    private final AuditLogsRepository logRepository;
    private final LedgerRepository ledgerRep;
    private final PaymentRequestRepository requestRep;

    public PaymentRequestService(
            AccountRepository accountRep, AccountCredentialsRepository credentialsRep,
            TransactionRepository transactionRep, AuditLogsRepository logRepository,
            LedgerRepository ledgerRep, PaymentRequestRepository requestRep) {
        this.accountRep = accountRep;
        this.credentialsRep = credentialsRep;
        this.transactionRep = transactionRep;
        this.logRepository = logRepository;
        this.ledgerRep = ledgerRep;
        this.requestRep = requestRep;
    }

    @Transactional(noRollbackFor = {
            ResourceNotFoundException.class,
            ResourceAlreadyRegisteredException.class})
    public PaymentRequestResponse newPaymentRequest(Long recipientAccount, NewPaymentRequest request) {

        if (requestRep.existsByExternalReference(request.externalReference())) {
            logRepository.save(AuditLogs.failure(
                    null, recipientAccount.toString(), request.amount(),
                    TransactionType.PAYMENT_REQUEST, FailureReason.DUPLICATED, request.externalReference()));
            throw new ResourceAlreadyRegisteredException("Duplicated payment request.");
        }

        Account recipient = accountRep.findById(recipientAccount).orElse(null);
        if (recipient == null) {
            logRepository.save(
                    AuditLogs.failure(null,
                            String.valueOf(recipientAccount),
                            request.amount(), TransactionType.PAYMENT_REQUEST,
                            FailureReason.RECIPIENT_ACCOUNT_NOT_FOUND, request.externalReference()));
            throw new ResourceNotFoundException(ErrorMessages.ACCOUNT_NOT_FOUND);
        }
        Transaction transaction = new Transaction(
                TransactionType.PAYMENT_REQUEST, null, recipient, request.amount(),
                TransactionStatus.PENDING, request.paymentMethod(), request.externalReference());
        transactionRep.save(transaction);
        PaymentRequest payRequest = new PaymentRequest(
                request.externalReference(), null, recipient, request.paymentMethod(),
                request.amount(), transaction, PaymentRequestStatus.PENDING);
        String paymentCode = PaymentCodeGenerator.generate(
                request.paymentMethod(), request.amount(), payRequest.getExternalReference(), recipientAccount);
        payRequest.setPaymentCode(paymentCode);
        requestRep.save(payRequest);
        transaction.addPaymentRequestList(payRequest);
        logRepository.save(
                AuditLogs.pending(transaction, payRequest));
        return new PaymentRequestResponse(payRequest);
    }

    @Transactional(noRollbackFor = {
            ResourceNotFoundException.class,
            InvalidStatusException.class,
            ExpiredPaymentRequestException.class,
            InvalidAccountStatusException.class,
            InsufficientBalanceException.class})
    public PaymentRequestResponse completePaymentRequest(Long senderAccount, ConfirmPayRequest request) {

        PaymentRequest payRequest = requestRep.findByPaymentCodeForUpdate(request.paymentCode())
                .orElse(null);
        if (payRequest == null) {
            logRepository.save(AuditLogs.failure(senderAccount.toString(), null,
                    request.amount(), TransactionType.PAYMENT_REQUEST, FailureReason.PAYMENT_REQUEST_NOT_FOUND));
            throw new ResourceNotFoundException(ErrorMessages.INVALID_PAYMENT_CODE);
        }
        Transaction transaction = transactionRep.findByIdForUpdate(payRequest.getTransaction().getId())
                .orElse(null);
        if (transaction == null) {
            logRepository.save(AuditLogs.failure(null, payRequest,
                    FailureReason.TRANSACTION_NOT_FOUND, payRequest.getExternalReference()));
            throw new ResourceNotFoundException(ErrorMessages.TRANSACTION_NOT_FOUND);
        }
        if (!transaction.getStatus().equals(TransactionStatus.PENDING)) {
            logRepository.save(AuditLogs.failure(transaction, payRequest,
                    FailureReason.INVALID_TRANSACTION_STATUS, payRequest.getExternalReference()));
            throw new InvalidStatusException(ErrorMessages.INVALID_PAYMENT_STATUS);
        }
        if (!payRequest.getStatus().equals(PaymentRequestStatus.PENDING)) {
            logRepository.save(AuditLogs.failure(transaction, payRequest,
                    FailureReason.INVALID_PAYMENT_REQUEST_STATUS, payRequest.getExternalReference()));
            throw new InvalidStatusException(ErrorMessages.INVALID_PAYMENT_STATUS);
        }
        if (payRequest.getExpiresAt().isBefore(LocalDateTime.now())) {
            payRequest.setStatus(PaymentRequestStatus.EXPIRED);
            logRepository.save(AuditLogs.failure(transaction, payRequest,
                    FailureReason.EXPIRED_PAYMENT_REQUEST, payRequest.getExternalReference()));
            throw new ExpiredPaymentRequestException();
        }

        Account sender = accountRep.findByIdForUpdate(senderAccount)
                .orElse(null);
        if (sender == null) {
            logRepository.save(AuditLogs.failure(transaction, payRequest,
                    FailureReason.SENDER_ACCOUNT_NOT_FOUND, payRequest.getExternalReference()));
            throw new ResourceNotFoundException(ErrorMessages.ACCOUNT_NOT_FOUND);
        }
        if (!sender.getStatus().equals(AccountStatus.ACTIVE)) {
            logRepository.save(AuditLogs.failure(transaction, payRequest,
                    FailureReason.ACCOUNT_FROZEN, payRequest.getExternalReference()));
            throw new InvalidAccountStatusException(ErrorMessages.ACCOUNT_FROZEN);
        }
        if (sender.getBalance().compareTo(payRequest.getAmount()) < 0) {
            logRepository.save(AuditLogs.failure(transaction, payRequest,
                    FailureReason.INSUFFICIENT_BALANCE, payRequest.getExternalReference()));
            throw new InsufficientBalanceException();
        }

        Account recipient = payRequest.getRecipient();
        if (recipient == null) {
            logRepository.save(AuditLogs.failure(transaction, payRequest,
                    FailureReason.RECIPIENT_ACCOUNT_NOT_FOUND, payRequest.getExternalReference()));
            throw new ResourceNotFoundException(ErrorMessages.RECIPIENT_NOT_FOUND);
        }

        sender.setBalance(sender.getBalance().subtract(transaction.getAmount()));
        recipient.setBalance(recipient.getBalance().add(transaction.getAmount()));
        payRequest.setSender(sender);
        transaction.setSender(sender);
        payRequest.setStatus(PaymentRequestStatus.PAID);
        payRequest.setCompletedAt(LocalDateTime.now());
        transaction.setStatus(TransactionStatus.APPROVED);
        transaction.setCompletedAt(LocalDateTime.now());
        transaction.setCompletedPayRequest(payRequest);

        List<PaymentRequest> list = requestRep.findPendingByTransactionId(transaction.getId());
        for (PaymentRequest r : list) {
            r.setStatus(PaymentRequestStatus.CANCELED);
        }

        ledgerRep.save(FinancialLedger.newEntry(transaction));
        logRepository.save(AuditLogs.success(transaction, payRequest, payRequest.getExternalReference()));

        return new PaymentRequestResponse(payRequest);
    }

    // New PaymentRequest for existing Transaction.
    @Transactional(noRollbackFor = {
            ResourceNotFoundException.class,
            InvalidStatusException.class,
            ResourceAlreadyRegisteredException.class,
            UnauthorizedAccessException.class})
    public PaymentRequestResponse addPaymentRequest(Long accountNumber, AddPaymentRequest request) {

        if (requestRep.existsByExternalReference(request.externalReference())) {
            logRepository.save(AuditLogs.failure(null, accountNumber.toString(), null,
                    TransactionType.PAYMENT_REQUEST, FailureReason.DUPLICATED, request.externalReference()));
            throw new ResourceAlreadyRegisteredException(ErrorMessages.DUPLICATED_PAYMENT_REQUEST);
        }

        Account recipient = accountRep.findById(accountNumber)
                .orElse(null);
        if (recipient == null) {
            logRepository.save(AuditLogs.failure(
                    null, accountNumber.toString(), null, TransactionType.PAYMENT_REQUEST,
                    FailureReason.RECIPIENT_ACCOUNT_NOT_FOUND, request.externalReference()));
            throw new ResourceNotFoundException(ErrorMessages.RECIPIENT_NOT_FOUND);
        }

        Transaction transaction = transactionRep.findByIdForUpdate(request.transactionId())
                .orElse(null);
        if (transaction == null) {
            logRepository.save(AuditLogs.failure(
                    null, accountNumber.toString(), null, TransactionType.PAYMENT_REQUEST,
                    FailureReason.TRANSACTION_NOT_FOUND, request.externalReference()));
            throw new ResourceNotFoundException(ErrorMessages.TRANSACTION_NOT_FOUND);
        }
        if (!recipient.equals(transaction.getRecipient())) {
            logRepository.save(AuditLogs.failure(null, accountNumber.toString(), transaction.getAmount(),
                    TransactionType.PAYMENT_REQUEST, FailureReason.NOT_AUTHORIZED));
            throw new UnauthorizedAccessException();
        }
        if (!transaction.getStatus().equals(TransactionStatus.PENDING)) {
            logRepository.save(AuditLogs.failure(transaction, null,
                    FailureReason.INVALID_TRANSACTION_STATUS, request.externalReference()));
            throw new InvalidStatusException(ErrorMessages.INVALID_PAYMENT_STATUS);
        }

        String paymentCode = PaymentCodeGenerator.generate(
                request.paymentMethod(), transaction.getAmount(), request.externalReference(), accountNumber);
        PaymentRequest newPayRequest = new PaymentRequest(transaction, request, paymentCode);

        requestRep.save(newPayRequest);
        logRepository.save(AuditLogs.pending(transaction, newPayRequest));

        return new PaymentRequestResponse(newPayRequest);
    }
}
