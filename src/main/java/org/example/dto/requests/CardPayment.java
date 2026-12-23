package org.example.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.example.dto.ValidationPatterns;
import org.example.exceptions.ErrorMessages;

import java.math.BigDecimal;
import java.util.UUID;

public record CardPayment(

        @NotNull
        UUID externalReference,

        @Pattern(regexp = ValidationPatterns.CARD_NUMBER_REGEX, message = ErrorMessages.UNAUTHORIZED)
        String cardNumber,

        @NotNull
        @Positive
        BigDecimal amount
) {
}
