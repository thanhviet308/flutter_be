package com.example.backend.controller;

import com.example.backend.models.User;
import com.example.backend.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody RegisterRequest req) {
        User u = authService.register(req.email(), req.password(), req.displayName());
        return ResponseEntity.ok(u);
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest req) {
        String token = authService.login(req.email(), req.password());
        return Map.of("token", token);
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        if (auth == null)
            throw new ResourceNotFound("Not authenticated");
        return Map.of("name", auth.getName());
    }

    public record RegisterRequest(@NotBlank @Email String email, @NotBlank String password, String displayName) {
    }

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {
    }
}
