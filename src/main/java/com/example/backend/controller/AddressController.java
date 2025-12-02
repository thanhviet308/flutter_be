package com.example.backend.controller;

import com.example.backend.models.*;
import com.example.backend.service.AddressService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AddressController {
    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping("/wallets/{walletId}/addresses")
    public List<Address> list(@PathVariable Long walletId, Authentication auth) {
        return addressService.listByWallet(walletId, auth != null ? auth.getName() : null);
    }

    @PostMapping("/wallets/{walletId}/addresses")
    public ResponseEntity<Address> create(@PathVariable Long walletId, @RequestBody CreateAddress req,
            Authentication auth) {
        Address a = Address.builder()
                .address(req.address())
                .label(req.label())
                .build();
        Address saved = addressService.create(walletId, a, req.networkId(), auth != null ? auth.getName() : null);
        return ResponseEntity.created(URI.create("/api/addresses/" + saved.getId())).body(saved);
    }

    public record CreateAddress(@NotNull Long networkId, @NotBlank String address, String label) {
    }

    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<Address> update(@PathVariable Long addressId, @RequestBody UpdateAddress req,
            Authentication auth) {
        Address saved = addressService.updateLabel(addressId, auth != null ? auth.getName() : null, req.label());
        return ResponseEntity.ok(saved);
    }

    public record UpdateAddress(String label) {}

    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<Void> delete(@PathVariable Long addressId, Authentication auth) {
        addressService.delete(addressId, auth != null ? auth.getName() : null);
        return ResponseEntity.noContent().build();
    }
}
