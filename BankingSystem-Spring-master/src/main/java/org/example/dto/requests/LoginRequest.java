package org.example.dto.requests;

import jakarta.validation.constraints.*;
import org.example.dto.ValidationPatterns;
import org.example.exceptions.ErrorMessages;

public class LoginRequest {

    @NotBlank(message = ErrorMessages.INVALID_CREDENTIALS)
    @Pattern(regexp = ValidationPatterns.DOCUMENT_REGEX, message = ErrorMessages.INVALID_CREDENTIALS)
    private String document;

    @NotBlank(message = ErrorMessages.INVALID_CREDENTIALS)
    @Pattern(regexp = ValidationPatterns.PASSWORD_REGEX, message = ErrorMessages.INVALID_CREDENTIALS)
    private String password;

    protected LoginRequest() {}

    public String getDocument() {
        return document;
    }

    public void setDocument(String newDocument) {
        this.document = newDocument;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String newPassword) {
        this.password = newPassword;
    }
}
