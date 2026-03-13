package com.library.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter,
                          CustomUserDetailsService userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — not needed for stateless JWT APIs (no browser session/cookies)
            .csrf(AbstractHttpConfigurer::disable)

            // Stateless: no server-side session. Every request must carry its own JWT.
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            .authorizeHttpRequests(auth -> auth

                // ── PUBLIC ENDPOINTS (no token required) ──────────────────────────
                .requestMatchers("/api/auth/**").permitAll()

                // ── BOOK ENDPOINTS ────────────────────────────────────────────────
                // Anyone authenticated (ADMIN or MEMBER) can browse books
                .requestMatchers(HttpMethod.GET, "/api/books/**").authenticated()
                // Only ADMIN can add, edit, or delete books
                .requestMatchers(HttpMethod.POST, "/api/books/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/books/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/books/**").hasRole("ADMIN")

                // ── MEMBER + LOAN ENDPOINTS ───────────────────────────────────────
                .requestMatchers("/api/members/**").hasRole("ADMIN")
                // Member can view their own penalties — must come before the broad ADMIN rule
                .requestMatchers(HttpMethod.GET, "/api/loans/my-penalties").authenticated()
                // Admin-only: clear a penalty
                .requestMatchers(HttpMethod.PATCH, "/api/loans/*/clear-penalty").hasRole("ADMIN")
                // All other loan management is ADMIN only
                .requestMatchers("/api/loans/**").hasRole("ADMIN")

                // Catch-all: any other request must be authenticated
                .anyRequest().authenticated()
            )

            // Plug in our JWT filter before Spring's default username/password filter.
            // This means JWT is checked first on every request.
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // Wires together our UserDetailsService + BCrypt encoder.
    // Spring Security calls this during login to verify the password.
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // BCrypt is the industry-standard one-way hash for passwords.
    // It adds salt automatically — same password hashes differently each time.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Exposes the AuthenticationManager bean so AuthServiceImpl can call
    // authenticationManager.authenticate(email, password) during login.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
