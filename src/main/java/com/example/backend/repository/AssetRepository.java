package com.example.backend.repository;

import com.example.backend.models.Asset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    Optional<Asset> findByNetworkIdAndContractAddrAndIsNative(Long networkId, String contractAddr, Boolean isNative);

    List<Asset> findByNetworkId(Long networkId);
}
