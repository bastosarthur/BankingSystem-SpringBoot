package org.example.services;


import org.example.exceptions.ResourceAlreadyRegisteredException;
import org.springframework.transaction.annotation.Transactional;
import org.example.dto.requests.NewPaymentRequest;
import org.example.dto.webhooks.PaymentWebHookUpdate;
import org.example.entities.Account;
import org.example.entities.AuditLogs;
import org.example.entities.PaymentRequest;
import org.example.entities.Transaction;
import org.example.enums.*;
import org.example.exceptions.ErrorMessages;
import org.example.exceptions.ResourceNotFoundException;
import org.example.repositories.*;
import org.example.utility.PaymentCodeGenerator;
import org.springframework.stereotype.Service;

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
    public PaymentWebHookUpdate newPaymentRequest(Long recipientAccount, NewPaymentRequest request) {

        if (requestRep.existsByExternalReference(request.externalReference())) {
            logRepository.save(AuditLogs.failure(
                    null, recipientAccount.toString(), request.amount(),
                    TransactionType.PAYMENT_REQUEST, FailureReason.DUPLICATED));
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
                TransactionStatus.PENDING, request.paymentMethod());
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
        return new PaymentWebHookUpdate(payRequest);
    }




}
