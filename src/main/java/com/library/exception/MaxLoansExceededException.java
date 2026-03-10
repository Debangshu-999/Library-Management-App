package com.library.exception;

public class MaxLoansExceededException extends LibraryException {
    public MaxLoansExceededException(String memberName) {
        super("Member '" + memberName + "' already has 2 active loans. Return a book before borrowing another.");
    }
}
