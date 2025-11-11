package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.models.Address;
import com.example.backend.models.AddressBalance;
import com.example.backend.models.Asset;
import com.example.backend.repository.AddressBalanceRepository;
import com.example.backend.repository.AddressRepository;
import com.example.backend.repository.AssetRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BalanceService {
    private final AddressBalanceRepository balances;
    private final AddressRepository addresses;
    private final AssetRepository assets;

    public BalanceService(AddressBalanceRepository balances, AddressRepository addresses, AssetRepository assets) {
        this.balances = balances;
        this.addresses = addresses;
        this.assets = assets;
    }

    public List<AddressBalance> listByAddress(Long addressId) {
        if (!addresses.existsById(addressId))
            throw new ResourceNotFound("Address not found: " + addressId);
        return balances.findByAddressId(addressId);
    }

    public AddressBalance upsert(Long addressId, Long assetId, BigDecimal quantity) {
        Address address = addresses.findById(addressId)
                .orElseThrow(() -> new ResourceNotFound("Address not found: " + addressId));
        Asset asset = assets.findById(assetId).orElseThrow(() -> new ResourceNotFound("Asset not found: " + assetId));
        AddressBalance existing = balances.findByAddressIdAndAssetId(address.getId(), asset.getId());
        AddressBalance b = existing == null ? AddressBalance.builder().address(address).asset(asset).build() : existing;
        b.setQuantity(quantity);
        return balances.save(b);
    }
}
