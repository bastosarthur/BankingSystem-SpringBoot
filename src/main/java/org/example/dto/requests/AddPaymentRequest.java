package org.example.dto.requests;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.example.enums.PaymentMethod;
import org.example.exceptions.ErrorMessages;

import java.util.UUID;

public record AddPaymentRequest(

        @NotNull
        UUID externalReference,

        @NotNull(message = ErrorMessages.INVALID_TRANSACTION_TYPE)
        PaymentMethod paymentMethod,

        @NotNull
        @Min(value = 100000000000L, message = ErrorMessages.INVALID_TRANSACTION_ID_FORMAT)
        Long transactionId

) {
}
