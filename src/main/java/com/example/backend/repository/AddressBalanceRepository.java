package com.example.backend.repository;

import com.example.backend.models.AddressBalance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AddressBalanceRepository extends JpaRepository<AddressBalance, Long> {
    List<AddressBalance> findByAddressId(Long addressId);

    AddressBalance findByAddressIdAndAssetId(Long addressId, Long assetId);
}
