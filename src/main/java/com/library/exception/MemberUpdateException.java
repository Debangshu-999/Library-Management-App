package com.library.exception;

public class MemberUpdateException extends LibraryException {
    public MemberUpdateException(String message, Throwable cause) {
        super("Failed to update member: " + message, cause);
    }
}
