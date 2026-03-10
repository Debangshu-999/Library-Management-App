package com.library.exception;

public class MemberNotFoundException extends LibraryException {
    public MemberNotFoundException(Long id) {
        super("Member not found with id: " + id);
    }
}
