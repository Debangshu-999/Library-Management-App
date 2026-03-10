package com.library.exception;

public class InvalidLoanOperationException extends LibraryException {
    public InvalidLoanOperationException(Long loanId) {
        super("Loan id " + loanId + " has already been closed. This operation is invalid.");
    }
}
