package com.library.exception;

public class OutstandingPenaltyException extends LibraryException {
    public OutstandingPenaltyException(String memberName) {
        super(memberName + " has an outstanding penalty. Please clear it before borrowing.");
    }
}
