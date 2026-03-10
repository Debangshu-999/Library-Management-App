package com.library.exception;

public class BookDeletionException extends LibraryException {
    public BookDeletionException(String message, Throwable cause) {
        super("Failed to delete book: " + message, cause);
    }
}
