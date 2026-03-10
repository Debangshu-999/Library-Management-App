package com.library.exception;

public class BookCreationException extends LibraryException {
    public BookCreationException(String message, Throwable cause) {
        super("Failed to add book: " + message, cause);
    }
}
