package org.example.dto.requests;

import org.example.entities.PaymentRequest;
import org.example.enums.PaymentMethod;
import org.example.enums.PaymentRequestStatus;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@JsonPropertyOrder({
        "transactionId",
        "payRequestId",
        "externalReference",
        "senderAccount",
        "recipientAccount",
        "paymentMethod",
        "paymentCode",
        "status",
        "amount",
        "createdAt",
        "completedAt",
        "paymentMethod",
        "paymentRequestId"
})

public record PayRequestUpdateWebhook(
        Long transactionId,
        Long payRequestId,
        UUID externalReference,
        Long senderAccount,
        Long recipientAccount,
        PaymentMethod paymentMethod,
        String paymentCode,
        BigDecimal amount,
        PaymentRequestStatus status,
        LocalDateTime createdAt,
        LocalDateTime expiresAt,
        LocalDateTime completedAt) {

    public PayRequestUpdateWebhook(PaymentRequest request) {
        this(
                request.getTransaction().getId(),
                request.getId(),
                request.getExternalReference(),
                request.getSender() != null ? request.getSender().getAccountNumber() : null,
                request.getRecipient().getAccountNumber(),
                request.getPaymentMethod(),
                request.getPaymentCode() != null ? request.getPaymentCode() : null,
                request.getAmount(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getExpiresAt(),
                request.getCompletedAt() != null ? request.getCompletedAt() : null
        );
    }
}
