package com.example.backend.controller;

import com.example.backend.models.User;
import com.example.backend.service.UserService;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping
    public List<User> list() {
        return users.list();
    }

    @GetMapping("/{id}")
    public User byId(@PathVariable Long id) {
        return users.get(id);
    }

    @GetMapping("/by-email")
    public User byEmail(@RequestParam @Email String email) {
        return users.list().stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst()
                .orElseThrow(() -> new ResourceNotFound("User not found: " + email));
    }

    @PostMapping
    public ResponseEntity<User> create(@RequestBody CreateUser req) {
        User u = User.builder()
                .email(req.email())
                .displayName(req.displayName())
                .build();
        User saved = users.create(u);
        return ResponseEntity.created(URI.create("/api/users/" + saved.getId())).body(saved);
    }

    public record CreateUser(@NotBlank @Email String email, String displayName) {
    }
}
