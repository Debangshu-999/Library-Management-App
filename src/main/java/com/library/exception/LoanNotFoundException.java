package com.library.exception;

public class LoanNotFoundException extends LibraryException {
    public LoanNotFoundException(Long id) {
        super("Loan not found with id: " + id);
    }
}
