package com.library.service;

import com.library.dto.AuthResponse;
import com.library.dto.LoginRequest;
import com.library.dto.RefreshTokenRequest;
import com.library.dto.RegisterRequest;
import com.library.exception.InvalidCredentialsException;
import com.library.exception.InvalidTokenException;
import com.library.exception.TokenExpiredException;
import com.library.exception.UserAlreadyExistsException;
import com.library.model.Member;
import com.library.model.RefreshToken;
import com.library.model.Role;
import com.library.model.User;
import com.library.repository.MemberRepository;
import com.library.repository.RefreshTokenRepository;
import com.library.repository.UserRepository;
import com.library.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final MemberRepository memberRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.refresh-token.expiration}")
    private long refreshTokenExpiration; // 604800000ms = 7 days

    public AuthServiceImpl(UserRepository userRepository,
                           MemberRepository memberRepository,
                           RefreshTokenRepository refreshTokenRepository,
                           JwtService jwtService,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    // ── REGISTER ─────────────────────────────────────────────────────────────
    // Creates a Member record + a linked User account with MEMBER role.
    // Issues tokens immediately so the user is logged in after registration.
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException(request.email());
        }

        // Create the library Member profile
        Member member = new Member();
        member.setName(request.name());
        member.setEmail(request.email());
        member.setPhone(request.phone());
        Member savedMember = memberRepository.save(member);

        // Create the auth User linked to that Member
        User user = new User(
                request.email(),
                passwordEncoder.encode(request.password()), // BCrypt hash — never store plain text
                Role.MEMBER,
                savedMember
        );
        User savedUser = userRepository.save(user);

        return issueTokens(savedUser);
    }

    // ── LOGIN ─────────────────────────────────────────────────────────────────
    // AuthenticationManager verifies email + password using BCrypt under the hood.
    // On success, revokes any existing refresh token and issues fresh ones.
    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            // This calls CustomUserDetailsService.loadUserByUsername() + BCrypt check
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
        } catch (BadCredentialsException e) {
            throw new InvalidCredentialsException();
        }

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        // Revoke any previous refresh token before issuing a new one
        refreshTokenRepository.revokeAllUserTokens(user);

        return issueTokens(user);
    }

    // ── REFRESH ───────────────────────────────────────────────────────────────
    // Token rotation: the old refresh token is revoked and replaced with a new one.
    // If someone steals a refresh token and tries to use it after rotation,
    // it will be found as revoked — a signal the account may be compromised.
    @Override
    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(InvalidTokenException::new);

        if (storedToken.isRevoked()) {
            throw new InvalidTokenException();
        }

        if (storedToken.getExpiresAt().isBefore(Instant.now())) {
            throw new TokenExpiredException();
        }

        // Revoke the used token (rotation — one-time use)
        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        // Issue brand new access + refresh tokens
        return issueTokens(storedToken.getUser());
    }

    // ── LOGOUT ────────────────────────────────────────────────────────────────
    // Revokes the refresh token so no new access tokens can be generated.
    // The current access token stays technically valid until its 15-min expiry —
    // acceptable because the window is short.
    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        RefreshToken storedToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(InvalidTokenException::new);

        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);
    }

    // ── SHARED TOKEN ISSUANCE ─────────────────────────────────────────────────
    // Used by register, login, and refresh — all produce the same AuthResponse shape.
    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshTokenValue = jwtService.generateRefreshToken();

        // Persist the refresh token so we can validate/revoke it later
        RefreshToken refreshToken = new RefreshToken(
                refreshTokenValue,
                user,
                Instant.now().plusMillis(refreshTokenExpiration)
        );
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(
                accessToken,
                refreshTokenValue,
                "Bearer",
                jwtService.getAccessTokenExpiration()
        );
    }
}
