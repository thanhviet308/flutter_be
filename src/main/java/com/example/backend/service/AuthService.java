package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.models.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.security.JwtService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository users, JwtService jwtService) {
        this.users = users;
        this.jwtService = jwtService;
    }

    public User register(String email, String password, String displayName) {
        users.findByEmail(email).ifPresent(u -> {
            throw new IllegalArgumentException("Email already registered");
        });
        User u = User.builder().email(email).displayName(displayName).passwordHash(passwordEncoder.encode(password))
                .build();
        return users.save(u);
    }

    public String login(String email, String password) {
        User u = users.findByEmail(email).orElseThrow(() -> new ResourceNotFound("User not found"));
        if (!passwordEncoder.matches(password, u.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        return jwtService.generateToken(u.getId(), u.getEmail());
    }
}
