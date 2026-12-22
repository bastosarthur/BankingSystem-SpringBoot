package org.example.utility;

import org.example.dto.requests.TransferRequest;
import org.example.enums.IdentifierType;

public class TransferRequestUtils {

    private TransferRequestUtils() {}

    public static RecipientIdentifier extractRecipient(TransferRequest request) {
        if (request.getRecipientAccount() != null) {
            return new RecipientIdentifier(
                    IdentifierType.ACCOUNT_NUMBER,
                    String.valueOf(request.getRecipientAccount()));
        }
        if (request.getRecipientPhone() != null && !request.getRecipientPhone().isBlank()) {
            return new RecipientIdentifier(
                    IdentifierType.PHONE,
                    request.getRecipientPhone());
        }
        if (request.getRecipientEmail() != null && !request.getRecipientEmail().isBlank()) {
            return new RecipientIdentifier(
                    IdentifierType.EMAIL,
                    request.getRecipientEmail());
        }
        if (request.getRecipientDocument() != null && !request.getRecipientDocument().isBlank()) {
            return new RecipientIdentifier(
                    IdentifierType.DOCUMENT,
                    request.getRecipientDocument());
        }
        throw new IllegalArgumentException("No recipient identifier provided");
    }
}
