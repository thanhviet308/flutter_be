package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.models.Asset;
import com.example.backend.repository.AssetRepository;
import com.example.backend.repository.NetworkRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssetService {
    private final AssetRepository assets;
    private final NetworkRepository networks;

    public AssetService(AssetRepository assets, NetworkRepository networks) {
        this.assets = assets;
        this.networks = networks;
    }

    public List<Asset> listByNetwork(Long networkId) {
        if (!networks.existsById(networkId))
            throw new ResourceNotFound("Network not found: " + networkId);
        return assets.findByNetworkId(networkId);
    }

    public Asset create(Long networkId, Asset a) {
        var network = networks.findById(networkId)
                .orElseThrow(() -> new ResourceNotFound("Network not found: " + networkId));
        a.setNetwork(network);
        return assets.save(a);
    }
}
