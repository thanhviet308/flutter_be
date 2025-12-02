package com.example.backend.repository;

import com.example.backend.enums.AssetType;
import com.example.backend.models.AddressBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AddressBalanceRepository extends JpaRepository<AddressBalance, Long> {
    List<AddressBalance> findByAddressId(Long addressId);

    AddressBalance findByAddressIdAndAssetId(Long addressId, Long assetId);

    @Query("select b from AddressBalance b where b.address.wallet.user.id = :userId and b.asset.assetType = :assetType")
    List<AddressBalance> findByUserIdAndAssetType(@Param("userId") Long userId, @Param("assetType") AssetType assetType);
}
