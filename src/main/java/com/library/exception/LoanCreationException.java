package com.library.exception;

public class LoanCreationException extends LibraryException {
    public LoanCreationException(String message, Throwable cause) {
        super("Failed to create loan: " + message, cause);
    }
}
