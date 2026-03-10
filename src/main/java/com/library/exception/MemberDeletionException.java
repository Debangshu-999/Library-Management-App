package com.library.exception;

public class MemberDeletionException extends LibraryException {
    public MemberDeletionException(String message, Throwable cause) {
        super("Failed to delete member: " + message, cause);
    }
}
