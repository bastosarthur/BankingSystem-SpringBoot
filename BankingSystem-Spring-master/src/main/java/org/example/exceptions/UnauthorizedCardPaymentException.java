package org.example.exceptions;

public class UnauthorizedCardPaymentException extends RuntimeException {

    public UnauthorizedCardPaymentException() {
        super(ErrorMessages.UNAUTHORIZED);
    }
}
