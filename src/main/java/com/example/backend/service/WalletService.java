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

    public List<Wallet> listByUser(Long userId, String requesterEmail) {
        User user = users.findById(userId).orElseThrow(() -> new ResourceNotFound("User not found: " + userId));
        assertUserOwnership(user, requesterEmail);
        return wallets.findByUserId(userId);
    }

    public Wallet create(Long userId, Wallet w, String requesterEmail) {
        User user = users.findById(userId).orElseThrow(() -> new ResourceNotFound("User not found: " + userId));
        assertUserOwnership(user, requesterEmail);
        w.setUser(user);
        // Không lưu private key theo yêu cầu bảo mật
        w.setEncryptedPriv(null);
        return wallets.save(w);
    }

    public Wallet update(Long walletId, String requesterEmail, String name, com.example.backend.enums.WalletMode mode) {
        Wallet wallet = wallets.findById(walletId)
                .orElseThrow(() -> new ResourceNotFound("Wallet not found: " + walletId));
        assertUserOwnership(wallet.getUser(), requesterEmail);
        if (name != null && !name.isBlank()) {
            wallet.setName(name);
        }
        if (mode != null) {
            wallet.setMode(mode);
        }
        // Không lưu private key
        wallet.setEncryptedPriv(null);
        return wallets.save(wallet);
    }

    public void delete(Long walletId, String requesterEmail) {
        Wallet wallet = wallets.findById(walletId)
                .orElseThrow(() -> new ResourceNotFound("Wallet not found: " + walletId));
        assertUserOwnership(wallet.getUser(), requesterEmail);
        wallets.delete(wallet);
    }

    private void assertUserOwnership(User user, String requesterEmail) {
        if (requesterEmail == null) {
            throw new org.springframework.security.access.AccessDeniedException("Forbidden: unauthenticated");
        }
        if (!user.getEmail().equals(requesterEmail)) {
            throw new org.springframework.security.access.AccessDeniedException(
                String.format("Forbidden: user email mismatch. Expected: %s, Got: %s", user.getEmail(), requesterEmail)
            );
        }
    }
}
