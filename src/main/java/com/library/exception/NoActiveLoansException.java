package com.library.exception;

public class NoActiveLoansException extends LibraryException {
    public NoActiveLoansException(String memberName) {
        super("Member '" + memberName + "' has no active loans.");
    }
}
