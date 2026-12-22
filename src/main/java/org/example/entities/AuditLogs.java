package org.example.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.example.enums.*;
import org.hibernate.annotations.*;
import org.hibernate.generator.EventType;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "audit_logs", schema = "banking")
public class AuditLogs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long logId;

    @Column(name = "sender_account", updatable = false)
    private String senderAccount;

    @Column(name = "recipient_account", updatable = false)
    private String recipientAccount;

    @Column(name = "transaction_id", updatable = false)
    private Long transactionId;

    @Column(name = "payment_request_id", updatable = false)
    private Long paymentRequestId;

    @Column(name = "external_reference", updatable = false)
    private UUID externalReference;

    @Column(name = "card_number", updatable = false)
    private String cardNumber;

    @Column(name = "amount", updatable = false)
    private BigDecimal amount;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "type", updatable = false)
    private TransactionType type;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "result", updatable = false, nullable = false)
    private AttemptResult attemptResult;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "failure_reason", updatable = false)
    private FailureReason failureReason;

    @Generated(event = EventType.INSERT)
    @Column(name = "date_time", updatable = false)
    private LocalDateTime createdAt;

    protected AuditLogs() {}

    public static AuditLogs success(Transaction transaction, PaymentRequest request, UUID externalReference) {
        AuditLogs log = new AuditLogs();
        log.transactionId = transaction.getId();
        log.senderAccount =
                transaction.getSender() != null ? transaction.getSender().getAccountNumber().toString() : null;
        log.recipientAccount =
                transaction.getRecipient() != null ? transaction.getRecipient().getAccountNumber().toString() : null;
        log.amount = transaction.getAmount();
        log.type = transaction.getType();
        log.attemptResult = AttemptResult.SUCCESS;
        if (request != null) {
            log.paymentRequestId = request.getId();
            log.externalReference = request.getExternalReference();
        }
        if (TransactionType.CARD_PAYMENT.equals(transaction.getType())) {
            log.cardNumber = transaction.getCardNumber();
            log.externalReference = externalReference;
        }
        return log;
    }

    public static AuditLogs pending(Transaction transaction, PaymentRequest request) {
        AuditLogs log = new AuditLogs();
        log.transactionId = transaction.getId();
        log.senderAccount =
                transaction.getSender() != null ? transaction.getSender().getAccountNumber().toString() : null;
        log.recipientAccount =
                transaction.getRecipient() != null ? transaction.getRecipient().getAccountNumber().toString() : null;
        log.amount = transaction.getAmount();
        log.type = transaction.getType();
        log.attemptResult = AttemptResult.PENDING;
        if (request != null) {
            log.paymentRequestId = request.getId();
            log.externalReference = request.getExternalReference();
        }
        return log;
    }

    public static AuditLogs failure(Transaction transaction, PaymentRequest request, FailureReason reason,
                                    UUID externalReference) {
        AuditLogs log = new AuditLogs();
        if (transaction != null) {
            log.transactionId = transaction.getId() != null ? transaction.getId() : null;
            log.senderAccount =
                    transaction.getSender() != null ? transaction.getSender().getAccountNumber().toString() : null;
            log.recipientAccount =
                    transaction.getRecipient() != null ? transaction.getRecipient().getAccountNumber().toString() : null;
            log.amount = transaction.getAmount() != null ? transaction.getAmount() : null;
            log.type = transaction.getType();
            if (TransactionType.CARD_PAYMENT.equals(transaction.getType())) {
                log.cardNumber = transaction.getCardNumber();
                log.externalReference = externalReference;
            }
        }
        if (request != null) {
            log.paymentRequestId = request.getId();
            log.externalReference = request.getExternalReference();
        }
        log.attemptResult = AttemptResult.FAILED;
        log.failureReason = reason;
        return log;
    }

    public static AuditLogs failure(String senderAccount, String recipientAccount, BigDecimal amount,
                                    TransactionType type, FailureReason reason) {
        AuditLogs log = new AuditLogs();
        log.senderAccount = senderAccount;
        log.recipientAccount = recipientAccount;
        log.amount = amount;
        log.type = type;
        log.attemptResult = AttemptResult.FAILED;
        log.failureReason = reason;
        return log;
    }

    // For External Payment Requests
    public static AuditLogs failure(String senderAccount, String recipientAccount, BigDecimal amount,
                                    TransactionType type, FailureReason reason, UUID externalReference) {
        AuditLogs log = new AuditLogs();
        log.senderAccount = senderAccount;
        log.recipientAccount = recipientAccount;
        log.amount = amount;
        log.type = type;
        log.attemptResult = AttemptResult.FAILED;
        log.failureReason = reason;
        log.externalReference = externalReference;
        return log;
    }

    public Long getLogId() {
        return logId;
    }

    public String getSenderAccount() {
        return senderAccount;
    }

    public String getRecipientAccount() {
        return recipientAccount;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public Long getPaymentRequestId() {
        return paymentRequestId;
    }

    public UUID getExternalReference() {
        return externalReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public AttemptResult getAttemptResult() {
        return attemptResult;
    }

    public FailureReason getFailureReason() {
        return failureReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


}
