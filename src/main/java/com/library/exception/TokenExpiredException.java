package com.library.exception;

public class TokenExpiredException extends LibraryException {
    public TokenExpiredException() {
        super("Refresh token has expired. Please log in again.");
    }
}
