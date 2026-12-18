package org.example.dto.records;

import org.example.enums.PaymentMethod;

import java.math.BigDecimal;
import java.util.UUID;

public record NewPaymentRequest(
        UUID externalReference,
        PaymentMethod paymentMethod,
        BigDecimal amount
) {
}
