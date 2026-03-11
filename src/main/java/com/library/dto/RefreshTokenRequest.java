package com.library.dto;

// Sent by the frontend when the access token is about to expire.
// Contains only the refresh token — no credentials needed.
public record RefreshTokenRequest(
        String refreshToken
) {}
