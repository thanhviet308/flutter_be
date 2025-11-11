package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.models.User;
import com.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public List<User> list() {
        return users.findAll();
    }

    public User get(Long id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFound("User not found: " + id));
    }

    public User create(User u) {
        return users.save(u);
    }
}
