package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.models.Asset;
import com.example.backend.models.Price;
import com.example.backend.repository.AssetRepository;
import com.example.backend.repository.PriceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PriceService {
    private final PriceRepository prices;
    private final AssetRepository assets;

    public PriceService(PriceRepository prices, AssetRepository assets) {
        this.prices = prices;
        this.assets = assets;
    }

    public List<Price> listByAsset(Long assetId) {
        if (!assets.existsById(assetId))
            throw new ResourceNotFound("Asset not found: " + assetId);
        return prices.findByAssetId(assetId);
    }

    public Price create(Long assetId, Price p) {
        Asset asset = assets.findById(assetId).orElseThrow(() -> new ResourceNotFound("Asset not found: " + assetId));
        p.setAsset(asset);
        return prices.save(p);
    }
}
