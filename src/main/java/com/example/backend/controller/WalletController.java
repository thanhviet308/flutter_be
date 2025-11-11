package com.example.backend.controller;

import com.example.backend.enums.WalletMode;
import com.example.backend.models.Wallet;
import com.example.backend.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/users/{userId}/wallets")
    public List<Wallet> walletsByUser(@PathVariable Long userId) {
        return walletService.listByUser(userId);
    }

    @PostMapping("/users/{userId}/wallets")
    public ResponseEntity<Wallet> create(@PathVariable Long userId, @RequestBody CreateWallet req) {
        Wallet w = Wallet.builder()
                .name(req.name())
                .mode(req.mode() == null ? WalletMode.WATCH : req.mode())
                .publicKey(req.publicKey())
                .encryptedPriv(req.encryptedPriv())
                .build();
        Wallet saved = walletService.create(userId, w);
        return ResponseEntity.created(URI.create("/api/wallets/" + saved.getId())).body(saved);
    }

    public record CreateWallet(String name, WalletMode mode, String publicKey, String encryptedPriv) {
    }
}
