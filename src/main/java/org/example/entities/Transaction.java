package org.example.entities;
import org.example.enums.*;

import jakarta.persistence.*;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.generator.EventType;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "transactions", schema = "banking")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "type", nullable = false)
    private TransactionType type;

    @ManyToOne
    @JoinColumn(name = "sender_account")
    private Account sender;

    @ManyToOne
    @JoinColumn(name = "recipient_account")
    private Account recipient;

    @Column(name = "amount", nullable = false, updatable = false)
    private BigDecimal amount;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false)
    private TransactionStatus status;

    @Generated(event = EventType.INSERT)
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "payment_method")
    private PaymentMethod paymentMethod;

    @Column(name = "external_reference", unique = true)
    private UUID externalReference;

    @Column(name = "card_number", length = 16)
    private String cardNumber;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pay_request_id")
    private PaymentRequest completedPayRequest;

    @OneToMany(mappedBy = "transaction", fetch = FetchType.LAZY)
    private List<PaymentRequest> paymentRequestsList = new ArrayList<>();

    protected Transaction() {}

    // Deposits || Withdraws || Transfers
    public Transaction(TransactionType type, Account sender, Account recipient, BigDecimal amount,
                       TransactionStatus status) {
        this.type = type;
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        this.status = status;
    }

    // Card Payments / Payment Requests
    public Transaction(TransactionType type, Account sender, Account recipient, BigDecimal amount,
                       TransactionStatus status, PaymentMethod paymentMethod, UUID externalReference) {
        this.type = type;
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        this.status = status;
        this.paymentMethod = paymentMethod;
        if (PaymentMethod.CARD.equals(paymentMethod)) {
            this.cardNumber = sender.getCardNumber();
        }
        this.externalReference = externalReference;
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

    public void setExternalReference(UUID externalReference) {
        this.externalReference = externalReference;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType newType) {
        this.type = newType;
    }

    public Account getSender() {
        return sender;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String newCardNumber) {
        this.cardNumber = newCardNumber;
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

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus newStatus) {
        this.status = newStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime newCompletedAt) {
        this.completedAt = newCompletedAt;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod newPaymentMethod) {
        this.paymentMethod = newPaymentMethod;
    }

    public List<PaymentRequest> getPaymentRequestsList() {
        return paymentRequestsList;
    }

    public void addPaymentRequestList(PaymentRequest newPaymentRequest) {
        paymentRequestsList.add(newPaymentRequest);
    }

    public PaymentRequest getCompletedPayRequest() {
        return completedPayRequest;
    }

    public void setCompletedPayRequest(PaymentRequest newPaymentRequest) {
        if (this.completedPayRequest != null) {
            throw new IllegalStateException("PaymentRequest is already set.");
        }
        this.completedPayRequest = newPaymentRequest;
    }




}
