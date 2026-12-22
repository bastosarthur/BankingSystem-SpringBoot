package org.example.exceptions;

public class InvalidCardNumberException extends RuntimeException {

    public InvalidCardNumberException() {
        super(ErrorMessages.INVALID_CARD_NUMBER);
    }
}
