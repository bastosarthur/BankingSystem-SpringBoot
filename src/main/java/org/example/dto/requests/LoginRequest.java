package org.example.dto.requests;

import jakarta.validation.constraints.*;
import org.example.dto.ValidationPatterns;
import org.example.exceptions.ErrorMessages;

public record LoginRequest(

        @NotBlank(message = ErrorMessages.INVALID_CREDENTIALS)
        @Pattern(regexp = ValidationPatterns.DOCUMENT_REGEX, message = ErrorMessages.INVALID_CREDENTIALS)
        String document,

        @NotBlank(message = ErrorMessages.INVALID_CREDENTIALS)
        @Pattern(regexp = ValidationPatterns.PASSWORD_REGEX, message = ErrorMessages.INVALID_CREDENTIALS)
        String password) {
}
