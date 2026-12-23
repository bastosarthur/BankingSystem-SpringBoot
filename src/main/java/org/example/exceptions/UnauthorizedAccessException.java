package org.example.exceptions;

public class UnauthorizedAccessException extends RuntimeException {

    public UnauthorizedAccessException() {
        super(ErrorMessages.ACCESS_DENIED);
    }
}
