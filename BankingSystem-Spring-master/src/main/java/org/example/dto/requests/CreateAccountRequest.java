package org.example.dto.requests;

import org.example.dto.ValidationPatterns;
import org.example.enums.AccountType;
import jakarta.validation.constraints.*;
import org.example.exceptions.ErrorMessages;

public record CreateAccountRequest(

    @NotBlank(message = ErrorMessages.INCOMPLETE_REQUEST_MESSAGE)
    @Pattern(regexp = ValidationPatterns.NAME_REGEX, message = ErrorMessages.INVALID_NAME_FORMAT_MESSAGE)
    String name,

    @Pattern(regexp = ValidationPatterns.DOCUMENT_REGEX, message = ErrorMessages.INVALID_CPF_FORMAT_MESSAGE)
    String document,

    @NotBlank(message = ErrorMessages.INCOMPLETE_REQUEST_MESSAGE)
    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = ErrorMessages.INVALID_EMAIL_FORMAT_MESSAGE)
    String email,

    @NotBlank(message = ErrorMessages.INCOMPLETE_REQUEST_MESSAGE)
    @Pattern(regexp = ValidationPatterns.PHONE_REGEX, message = ErrorMessages.INVALID_PHONE_FORMAT_MESSAGE)
    String phone,

    @NotNull(message = ErrorMessages.INCOMPLETE_REQUEST_MESSAGE)
    AccountType type,

    @NotBlank(message = ErrorMessages.INCOMPLETE_REQUEST_MESSAGE)
    @Pattern(regexp = ValidationPatterns.PASSWORD_REGEX, message = ErrorMessages.INVALID_NEW_PASSWORD_FORMAT_MESSAGE)
    String password


    ) {
}
