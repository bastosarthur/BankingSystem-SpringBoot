package org.example.exceptions;

public class RecipientNotFoundException extends RuntimeException {

    public RecipientNotFoundException() {
        super(ErrorMessages.RECIPIENT_NOT_FOUND);
    }
}
