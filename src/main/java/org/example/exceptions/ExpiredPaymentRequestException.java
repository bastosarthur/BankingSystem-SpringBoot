package org.example.exceptions;

public class ExpiredPaymentRequestException extends RuntimeException {

    public ExpiredPaymentRequestException() {
        super(ErrorMessages.EXPIRED);
    }
}
