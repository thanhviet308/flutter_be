package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.models.User;
import com.example.backend.models.Wallet;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.WalletRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WalletService {
    private final WalletRepository wallets;
    private final UserRepository users;

    public WalletService(WalletRepository wallets, UserRepository users) {
        this.wallets = wallets;
        this.users = users;
    }

    public List<Wallet> listByUser(Long userId) {
        if (!users.existsById(userId)) {
            throw new ResourceNotFound("User not found: " + userId);
        }
        return wallets.findByUserId(userId);
    }

    public Wallet create(Long userId, Wallet w) {
        User user = users.findById(userId).orElseThrow(() -> new ResourceNotFound("User not found: " + userId));
        w.setUser(user);
        return wallets.save(w);
    }
}
