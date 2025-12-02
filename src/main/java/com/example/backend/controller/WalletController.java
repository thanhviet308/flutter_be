package com.example.backend.controller;

import com.example.backend.enums.WalletMode;
import com.example.backend.models.Wallet;
import com.example.backend.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
    public List<WalletView> walletsByUser(@PathVariable Long userId, Authentication auth) {
        List<Wallet> ws = walletService.listByUser(userId, auth != null ? auth.getName() : null);
        return ws.stream().map(WalletView::from).toList();
    }

    @PostMapping("/users/{userId}/wallets")
    public ResponseEntity<WalletView> create(@PathVariable Long userId, @RequestBody CreateWallet req, Authentication auth) {
        Wallet w = Wallet.builder()
                .name(req.name())
                .mode(req.mode() == null ? WalletMode.WATCH : req.mode())
                .publicKey(req.publicKey())
                // Không lưu private key theo yêu cầu
                .encryptedPriv(null)
                .build();
        Wallet saved = walletService.create(userId, w, auth != null ? auth.getName() : null);
        return ResponseEntity.created(URI.create("/api/wallets/" + saved.getId())).body(WalletView.from(saved));
    }

    public record CreateWallet(String name, WalletMode mode, String publicKey, String encryptedPriv) {
    }

    @PutMapping("/wallets/{walletId}")
    public ResponseEntity<WalletView> update(@PathVariable Long walletId, @RequestBody UpdateWallet req,
            Authentication auth) {
        Wallet saved = walletService.update(walletId, auth != null ? auth.getName() : null, req.name(), req.mode());
        return ResponseEntity.ok(WalletView.from(saved));
    }

    public record UpdateWallet(String name, WalletMode mode) {}

    public record WalletView(Long id, String name, String publicKey, WalletMode mode, java.time.OffsetDateTime createdAt) {
        public static WalletView from(Wallet w) {
            return new WalletView(w.getId(), w.getName(), w.getPublicKey(), w.getMode(), w.getCreatedAt());
        }
    }

    @DeleteMapping("/wallets/{walletId}")
    public ResponseEntity<Void> delete(@PathVariable Long walletId, Authentication auth) {
        walletService.delete(walletId, auth != null ? auth.getName() : null);
        return ResponseEntity.noContent().build();
    }
}
