package com.library.exception;

public class UserAlreadyExistsException extends LibraryException {
    public UserAlreadyExistsException(String email) {
        super("An account with email '" + email + "' already exists");
    }
}
