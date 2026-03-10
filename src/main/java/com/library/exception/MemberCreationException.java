package com.library.exception;

public class MemberCreationException extends LibraryException {
    public MemberCreationException(String message, Throwable cause) {
        super("Failed to add member: " + message, cause);
    }
}
