package com.library.security;

import com.library.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.access-token.expiration}")
    private long accessTokenExpiration; // 900000ms = 15 minutes

    // ── ACCESS TOKEN ─────────────────────────────────────────────────────────
    // Generates a signed JWT. The frontend can base64-decode the middle part to read:
    // { sub: email, userId: 1, role: "MEMBER", memberId: 3, iat: ..., exp: ... }
    // No separate /me API call needed — all user info lives inside the token.
    public String generateAccessToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getUserId());
        claims.put("role", user.getRole().name());
        // memberId only exists for MEMBER role — ADMINs have no linked Member record
        if (user.getMember() != null) {
            claims.put("memberId", user.getMember().getMemberId());
        }
        return buildToken(claims, user.getEmail(), accessTokenExpiration);
    }

    // ── REFRESH TOKEN ────────────────────────────────────────────────────────
    // NOT a JWT — just a random opaque string stored in the refresh_tokens table.
    // Two UUIDs joined gives 72 chars of randomness. Only meaningful via DB lookup.
    public String generateRefreshToken() {
        return UUID.randomUUID().toString() + UUID.randomUUID().toString();
    }

    // ── JWT BUILDER (only used for access tokens) ────────────────────────────
    // Builds the signed "xxxxx.yyyyy.zzzzz" JWT string.
    private String buildToken(Map<String, Object> extraClaims, String subject, long expiration) {
        return Jwts.builder()
                .claims(extraClaims)                                           // custom payload
                .subject(subject)                                              // "sub" = email
                .issuedAt(new Date())                                          // "iat"
                .expiration(new Date(System.currentTimeMillis() + expiration)) // "exp"
                .signWith(getSigningKey())                                     // HMAC-SHA256
                .compact();
    }

    // ── VALIDATION (called by JwtAuthenticationFilter on every request) ──────
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Exposed so AuthServiceImpl can include expiresIn in the AuthResponse
    public long getAccessTokenExpiration() {
        return accessTokenExpiration;
    }

    // ── GENERIC CLAIM EXTRACTOR ───────────────────────────────────────────────
    // T is a placeholder for any return type (String, Date, Long, etc.)
    // The caller passes a function telling us which claim to read:
    //   extractClaim(token, Claims::getSubject)    → returns String (email)
    //   extractClaim(token, Claims::getExpiration) → returns Date
    // This collapses what would otherwise be many separate methods into one.
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims); // runs the passed function against the claims
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    // Verifies the JWT signature then returns all claims as a map-like object
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Converts the hex secret from application.properties into a SecretKey
    // used for both signing (token issue) and verifying (every request)
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
