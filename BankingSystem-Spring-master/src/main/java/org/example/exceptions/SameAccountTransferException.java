package org.example.exceptions;

public class SameAccountTransferException extends RuntimeException {

    public SameAccountTransferException() {
        super("Same account transfer.");
    }
}
