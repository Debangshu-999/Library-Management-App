package com.library.config;

import com.library.model.Role;
import com.library.model.User;
import com.library.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Runs once on every app startup.
// Creates a default ADMIN account if one doesn't already exist.
// This is the only way to get an ADMIN — admins are not created via the register endpoint
// (which always creates MEMBER role users).
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@library.com")) {
            User admin = new User(
                    "admin@library.com",
                    passwordEncoder.encode("admin123"), // change this in production
                    Role.ADMIN,
                    null // ADMIN has no linked Member record
            );
            userRepository.save(admin);
            System.out.println("Default ADMIN created → email: admin@library.com | password: admin123");
        }
    }
}
