package org.example.utility;

import org.example.dto.requests.TransferRequest;
import org.example.enums.IdentifierType;

public class TransferRequestUtils {

    private TransferRequestUtils() {}

    public static RecipientIdentifier extractRecipient(TransferRequest request) {
        if (request.recipientAccount() != null) {
            return new RecipientIdentifier(
                    IdentifierType.ACCOUNT_NUMBER,
                    String.valueOf(request.recipientAccount()));
        }
        if (request.recipientPhone() != null && !request.recipientPhone().isBlank()) {
            return new RecipientIdentifier(
                    IdentifierType.PHONE,
                    request.recipientPhone());
        }
        if (request.recipientEmail() != null && !request.recipientEmail().isBlank()) {
            return new RecipientIdentifier(
                    IdentifierType.EMAIL,
                    request.recipientEmail());
        }
        if (request.recipientDocument() != null && !request.recipientDocument().isBlank()) {
            return new RecipientIdentifier(
                    IdentifierType.DOCUMENT,
                    request.recipientDocument());
        }
        throw new IllegalArgumentException("No recipient identifier provided");
    }
}
