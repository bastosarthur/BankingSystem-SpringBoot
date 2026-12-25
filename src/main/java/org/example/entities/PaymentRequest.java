package org.example.entities;

import jakarta.persistence.*;
import org.example.dto.requests.AddPaymentRequest;
import org.example.enums.PaymentMethod;
import org.example.enums.PaymentRequestStatus;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.generator.EventType;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "payment_requests", schema = "banking")
public class PaymentRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "external_reference", nullable = false, updatable = false, unique = true)
    private UUID externalReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_account")
    private Account sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_account", nullable = false, updatable = false)
    private Account recipient;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "payment_method", nullable = false, updatable = false)
    private PaymentMethod paymentMethod;

    @Column(name = "payment_code", nullable = false, updatable = false, unique = true)
    private String paymentCode;

    @Column(name = "amount", nullable = false, updatable = false)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id", nullable = false, updatable = false)
    private Transaction transaction;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false)
    private PaymentRequestStatus status;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Generated(event = EventType.INSERT)
    @Column(name = "expires_at", nullable = false, updatable = false)
    private LocalDateTime expiresAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    protected PaymentRequest() {}

    public PaymentRequest(UUID externalReference, Account sender, Account recipient, PaymentMethod paymentMethod,
                          BigDecimal amount, Transaction transaction, PaymentRequestStatus status) {
        this.externalReference = externalReference;
        this.sender = sender;
        this.recipient = recipient;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.transaction = transaction;
        this.status = status;
    }

    public PaymentRequest(UUID externalReference, Account sender, Account recipient, PaymentMethod paymentMethod,
                          BigDecimal amount, PaymentRequestStatus status) {
        this.externalReference = externalReference;
        this.sender = sender;
        this.recipient = recipient;
        this.paymentMethod = paymentMethod;
        this.amount = amount;
        this.status = status;
    }

    // New PaymentRequest for existing Transaction
    public PaymentRequest(Transaction tx, AddPaymentRequest request, String paymentCode) {
        this.externalReference = request.externalReference();
        this.sender = null;
        this.recipient = tx.getRecipient();
        this.paymentMethod = request.paymentMethod();
        this.amount = tx.getAmount();
        this.status = PaymentRequestStatus.PENDING;
        this.paymentCode = paymentCode;
        this.transaction = tx;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long newId) {
        this.id = newId;
    }

    public UUID getExternalReference() {
        return externalReference;
    }

    public void setExternalReference(UUID newExternalReference) {
        this.externalReference = newExternalReference;
    }

    public Account getSender() {
        return sender;
    }

    public void setSender(Account newSender) {
        this.sender = newSender;
    }

    public Account getRecipient() {
        return recipient;
    }

    public void setRecipient(Account newRecipient) {
        this.recipient = newRecipient;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod newPaymentMethod) {
        this.paymentMethod = newPaymentMethod;
    }

    public String getPaymentCode() {
        return paymentCode;
    }

    public void setPaymentCode(String newPaymentCode) {
        this.paymentCode = newPaymentCode;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public void setTransaction(Transaction newTransaction) {
        this.transaction = newTransaction;
    }

    public PaymentRequestStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentRequestStatus newStatus) {
        this.status = newStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime newCreatedAt) {
        this.createdAt = newCreatedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime newExpiresAt) {
        this.expiresAt = newExpiresAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime newCompletedAt) {
        this.completedAt = newCompletedAt;
    }
}
