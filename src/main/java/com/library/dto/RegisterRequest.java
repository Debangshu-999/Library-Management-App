package com.library.dto;

// Received when a new user signs up.
// Creates both a Member record and a linked User account.
public record RegisterRequest(
        String email,
        String password,
        String name,    // goes into Member.name
        String phone    // goes into Member.phone
) {}
