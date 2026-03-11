package com.library.exception;

public class InvalidTokenException extends LibraryException {
    public InvalidTokenException() {
        super("Invalid or malformed token");
    }
}
