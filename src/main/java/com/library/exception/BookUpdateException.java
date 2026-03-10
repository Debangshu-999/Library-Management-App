package com.library.exception;

public class BookUpdateException extends LibraryException {
    public BookUpdateException(String message, Throwable cause) {
        super("Failed to update book: " + message, cause);
    }
}
