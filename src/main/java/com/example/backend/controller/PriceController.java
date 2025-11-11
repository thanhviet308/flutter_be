package com.example.backend.controller;

import com.example.backend.models.Price;
import com.example.backend.service.PriceService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PriceController {
    private final PriceService priceService;

    public PriceController(PriceService priceService) {
        this.priceService = priceService;
    }

    @GetMapping("/assets/{assetId}/prices")
    public List<Price> list(@PathVariable Long assetId) {
        return priceService.listByAsset(assetId);
    }

    @PostMapping("/assets/{assetId}/prices")
    public ResponseEntity<Price> create(@PathVariable Long assetId, @RequestBody CreatePrice req) {
        Price p = Price.builder()
                .currency(req.currency())
                .price(req.price())
                .source(req.source())
                .asOf(req.asOf())
                .build();
        Price saved = priceService.create(assetId, p);
        return ResponseEntity.created(URI.create("/api/prices/" + saved.getId())).body(saved);
    }

    public record CreatePrice(@NotBlank String currency, @NotNull BigDecimal price, String source,
            OffsetDateTime asOf) {
    }
}
