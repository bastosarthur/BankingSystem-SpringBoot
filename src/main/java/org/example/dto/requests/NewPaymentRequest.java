package org.example.dto.requests;

import jakarta.validation.constraints.*;
import org.example.dto.ValidationPatterns;
import org.example.enums.PaymentMethod;
import org.example.exceptions.ErrorMessages;

import java.math.BigDecimal;
import java.util.UUID;

public record NewPaymentRequest(

        @NotNull
        UUID externalReference,

        @NotNull(message = ErrorMessages.INVALID_TRANSACTION_TYPE)
        PaymentMethod paymentMethod,

        @NotNull
        @Positive
        BigDecimal amount
) {
}
