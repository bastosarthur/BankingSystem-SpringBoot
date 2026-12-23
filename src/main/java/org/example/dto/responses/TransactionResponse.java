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
        "paymentMethod"
})

public record TransactionResponse(

        Long transactionId,
        TransactionType type,
        Long senderAccount,
        Long recipientAccount,
        BigDecimal amount,
        String cardNumber,
        TransactionStatus status,
        LocalDateTime createdAt,
        LocalDateTime completedAt,
        PaymentMethod paymentMethod) {

    public TransactionResponse(Transaction tx) {
        this(
                tx.getId(),
                tx.getType(),
                tx.getSender() != null ? tx.getSender().getAccountNumber() : null,
                tx.getRecipient() != null ? tx.getRecipient().getAccountNumber() : null,
                tx.getAmount(),
                tx.getCardNumber() != null ? tx.getCardNumber() : null,
                tx.getStatus(),
                tx.getCreatedAt(),
                tx.getCompletedAt() != null ? tx.getCompletedAt() : null,
                tx.getPaymentMethod() != null ? tx.getPaymentMethod() : null
        );
    }
}

