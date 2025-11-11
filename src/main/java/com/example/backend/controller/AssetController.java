package com.example.backend.controller;

import com.example.backend.enums.AssetType;
import com.example.backend.models.Asset;
import com.example.backend.service.AssetService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AssetController {
    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping("/networks/{networkId}/assets")
    public List<Asset> list(@PathVariable Long networkId) {
        return assetService.listByNetwork(networkId);
    }

    @PostMapping("/networks/{networkId}/assets")
    public ResponseEntity<Asset> create(@PathVariable Long networkId, @RequestBody CreateAsset req) {
        Asset a = Asset.builder()
                .assetType(req.assetType())
                .contractAddr(req.contractAddr())
                .symbol(req.symbol())
                .name(req.name())
                .decimals(req.decimals())
                .tokenStandard(req.tokenStandard())
                .isNative(req.isNative() != null ? req.isNative() : Boolean.FALSE)
                .metadata(req.metadata())
                .build();
        Asset saved = assetService.create(networkId, a);
        return ResponseEntity.created(URI.create("/api/assets/" + saved.getId())).body(saved);
    }

    public record CreateAsset(@NotNull AssetType assetType, String contractAddr, String symbol, String name,
            Integer decimals, String tokenStandard, Boolean isNative, JsonNode metadata) {
    }
}
