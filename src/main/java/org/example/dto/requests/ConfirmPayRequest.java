package org.example.dto.requests;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.example.exceptions.ErrorMessages;

import java.math.BigDecimal;

public record ConfirmPayRequest(

        @NotBlank(message = ErrorMessages.UNAUTHORIZED)
        String paymentCode,

        @Positive(message = ErrorMessages.UNAUTHORIZED)
        @Digits(integer = 13, fraction = 2, message = ErrorMessages.UNAUTHORIZED)
        BigDecimal amount
) {
}
