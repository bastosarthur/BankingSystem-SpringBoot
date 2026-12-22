package org.example.dto.requests;

import org.example.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ExternalPayRequest(
        UUID externalReference,
        Long sender,
        Long recipient,
        PaymentMethod method,
        BigDecimal amount
) {
}
