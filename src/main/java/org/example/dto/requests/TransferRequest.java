package org.example.dto.requests;

import org.example.dto.ValidationPatterns;
import org.example.exceptions.ErrorMessages;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class TransferRequest {

    @Pattern(regexp = ValidationPatterns.PHONE_REGEX, message = ErrorMessages.INVALID_PHONE_FORMAT_MESSAGE)
    private String recipientPhone;

    @Pattern(regexp = ValidationPatterns.EMAIL_REGEX, message = ErrorMessages.INVALID_EMAIL_FORMAT_MESSAGE)
    private String recipientEmail;

    @Min(value = 10000000, message = ErrorMessages.INVALID_RECIPIENT_FORMAT)
    private Long recipientAccount;

    @Pattern(regexp = ValidationPatterns.DOCUMENT_REGEX, message = ErrorMessages.INVALID_DOCUMENT_FORMAT_MESSAGE)
    private String recipientDocument;

    @NotNull(message = ErrorMessages.INCOMPLETE_REQUEST_MESSAGE)
    @Positive(message = ErrorMessages.INVALID_AMOUNT)
    @Digits(integer = 13, fraction = 2, message = ErrorMessages.INVALID_AMOUNT)
    private BigDecimal amount;

    public TransferRequest() {}

    @AssertTrue(message = ErrorMessages.UNIQUE_RECIPIENT_TRANSFER)
    public boolean isExactlyOneRecipientProvided() {
        int count = 0;
        if (recipientPhone != null && !recipientPhone.isBlank()) count++;
        if (recipientEmail != null && !recipientEmail.isBlank()) count++;
        if (recipientDocument != null && !recipientDocument.isBlank()) count++;
        if (recipientAccount != null) count++;
        return count == 1;
    }


    public String getRecipientPhone() {
        return recipientPhone;
    }

    public void setRecipientPhone(String newRecipientPhone) {
        this.recipientPhone = newRecipientPhone;

    }
    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String newRecipientEmail) {
        this.recipientEmail = newRecipientEmail;
    }

    public Long getRecipientAccount() {
        return recipientAccount;
    }

    public void setRecipientAccount(Long newRecipientAccount) {
        this.recipientAccount = newRecipientAccount;
    }

    public String getRecipientDocument() {
        return recipientDocument;
    }

    public void setRecipientDocument(String newRecipientDocument) {
        this.recipientDocument = newRecipientDocument;
    }
}
