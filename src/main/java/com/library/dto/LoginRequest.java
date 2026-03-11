package com.library.dto;

// Received on login — just credentials, no member data needed.
public record LoginRequest(
        String email,
        String password
) {}
