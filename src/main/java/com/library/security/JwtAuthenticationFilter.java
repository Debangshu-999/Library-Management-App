package com.library.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Runs once per request, before Spring Security's default filters.
// If the request has a valid JWT in the Authorization header,
// this filter authenticates the user in the SecurityContext so the
// request is allowed through to the controller.
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // Every JWT must arrive as:  Authorization: Bearer <token>
        final String authHeader = request.getHeader("Authorization");

        // No header or wrong format → skip filter, let SecurityConfig decide (likely 401)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Strip the "Bearer " prefix to get just the token string
        final String jwt = authHeader.substring(7);

        // Extract the email (stored as "sub" claim in the token)
        final String userEmail = jwtService.extractUsername(jwt);

        // If we got an email AND the user isn't already authenticated in this request
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Load the full user from DB to get their roles and check they still exist
            UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

            // Verify: signature valid + email matches + token not expired
            if (jwtService.isTokenValid(jwt, userDetails)) {

                // Create an authentication object with the user's roles
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,                        // no credentials needed (token already verified)
                                userDetails.getAuthorities() // ROLE_ADMIN or ROLE_MEMBER
                        );

                // Attach request metadata (IP, session) to the auth token
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Tell Spring Security this request is authenticated
                // Controllers can now use @PreAuthorize or hasRole() rules
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Pass the request to the next filter / controller
        filterChain.doFilter(request, response);
    }
}
