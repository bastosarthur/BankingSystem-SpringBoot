package org.example.exceptions;

public class InvalidDocumentException extends RuntimeException {

    public InvalidDocumentException() {
        super("Invalid document for account type.");
    }
}
