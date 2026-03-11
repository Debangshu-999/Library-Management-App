package com.library.dto;

// Returned after successful login, register, or token refresh.
// Frontend stores accessToken and refreshToken in sessionStorage.
// expiresIn tells the frontend exactly when to schedule the silent refresh.
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,   // always "Bearer"
        long expiresIn      // milliseconds until access token expires (e.g. 900000 = 15 min)
) {}
