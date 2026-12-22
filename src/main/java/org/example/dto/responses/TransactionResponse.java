package org.example.dto.responses;

import org.example.entities.*;
import org.example.enums.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({
        "transactionId",
        "type",
        "senderAccount",
        "recipientAccount",
        "status",
        "amount",
        "cardNumber",
        "createdAt",
        "completedAt",
        "paymentMethod",
        "paymentRequestId"
})

public class TransactionResponse {

    private Long transactionId;
    private TransactionType type;
    private Long senderAccount;
    private Long recipientAccount;
    private BigDecimal amount;
    private String cardNumber;
    private TransactionStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private PaymentMethod paymentMethod;
    private Long paymentRequestId;

    public TransactionResponse(Transaction tx) {
        this.transactionId = tx.getId();
        this.type = tx.getType();
        this.senderAccount = tx.getSender() != null ? tx.getSender().getAccountNumber() : null;
        this.recipientAccount = tx.getRecipient() != null ? tx.getRecipient().getAccountNumber() : null;
        this.amount = tx.getAmount();
        this.cardNumber = tx.getCardNumber() != null ? tx.getCardNumber() : null;
        this.status = tx.getStatus();
        this.createdAt = tx.getCreatedAt();
        this.completedAt = tx.getCompletedAt() != null ? tx.getCompletedAt() : null;
        this.paymentMethod = tx.getPaymentMethod() != null ? tx.getPaymentMethod() : null;
        this.paymentRequestId = tx.getCompletedPayRequest() != null ? tx.getCompletedPayRequest().getId() : null;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long newTransactionId) {
        this.transactionId = newTransactionId;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType newType) {
        this.type = newType;
    }

    public Long getSenderAccount() {
        return senderAccount;
    }

    public void setSenderAccount(Long newSenderAccount) {
        this.senderAccount = newSenderAccount;
    }

    public Long getRecipientAccount() {
        return recipientAccount;
    }

    public void setRecipientAccount(Long newRecipientAccount) {
        this.recipientAccount = newRecipientAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal newAmount) {
        this.amount = newAmount;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String newCardNumber) {
        this.cardNumber = newCardNumber;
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

    public void setCreatedAt(LocalDateTime newCreatedAt) {
        this.createdAt = newCreatedAt;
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

    public Long getPaymentRequestId() {
        return paymentRequestId;
    }

    public void setPaymentRequestId(Long newPaymentRequestId) {
        this.paymentRequestId = newPaymentRequestId;
    }


}
