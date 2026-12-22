package org.example.exceptions;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super(ErrorMessages.INVALID_CREDENTIALS);
    }
}
