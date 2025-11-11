package com.example.backend.controller;

import com.example.backend.models.*;
import com.example.backend.service.BalanceService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BalanceController {
    private final BalanceService balanceService;

    public BalanceController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @GetMapping("/addresses/{addressId}/balances")
    public List<AddressBalance> list(@PathVariable Long addressId) {
        return balanceService.listByAddress(addressId);
    }

    @PutMapping("/addresses/{addressId}/balances/{assetId}")
    public ResponseEntity<AddressBalance> upsert(@PathVariable Long addressId, @PathVariable Long assetId,
            @RequestBody UpdateBalance req) {
        AddressBalance saved = balanceService.upsert(addressId, assetId, req.quantity());
        return ResponseEntity.created(URI.create("/api/address-balances/" + saved.getId())).body(saved);
    }

    public record UpdateBalance(@NotNull BigDecimal quantity) {
    }
}
