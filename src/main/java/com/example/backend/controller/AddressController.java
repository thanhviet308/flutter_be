package com.example.backend.controller;

import com.example.backend.models.*;
import com.example.backend.service.AddressService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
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
    public List<Address> list(@PathVariable Long walletId) {
        return addressService.listByWallet(walletId);
    }

    @PostMapping("/wallets/{walletId}/addresses")
    public ResponseEntity<Address> create(@PathVariable Long walletId, @RequestBody CreateAddress req) {
        Address a = Address.builder()
                .address(req.address())
                .label(req.label())
                .build();
        Address saved = addressService.create(walletId, a, req.networkId());
        return ResponseEntity.created(URI.create("/api/addresses/" + saved.getId())).body(saved);
    }

    public record CreateAddress(@NotNull Long networkId, @NotBlank String address, String label) {
    }
}
