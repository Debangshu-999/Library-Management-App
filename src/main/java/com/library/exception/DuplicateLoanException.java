package com.library.exception;

public class DuplicateLoanException extends LibraryException {
    public DuplicateLoanException(String memberName, String bookTitle) {
        super("Member '" + memberName + "' already has '" + bookTitle + "' on loan.");
    }
}
