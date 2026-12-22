package org.example.exceptions;

public class PasswordPersistenceFailedException extends RuntimeException {

    public PasswordPersistenceFailedException(String message) {
        super(message);
    }
}
