package com.library.exception;

public class BookUnavailableException extends LibraryException {
    public BookUnavailableException(String bookTitle) {
        super("No available copies for '" + bookTitle + "'. All copies are currently on loan.");
    }
}
