package com.example.backend.repository;

import com.example.backend.models.Price;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PriceRepository extends JpaRepository<Price, Long> {
    List<Price> findByAssetId(Long assetId);

    List<Price> findByAssetIdAndCurrency(Long assetId, String currency);
}
