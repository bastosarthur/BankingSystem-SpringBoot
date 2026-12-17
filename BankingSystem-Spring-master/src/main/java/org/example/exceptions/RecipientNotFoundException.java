package org.example.exceptions;

public class RecipientNotFoundException extends RuntimeException {

    public RecipientNotFoundException() {
        super("Recipient account not found.");
    }
}
