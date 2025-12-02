package com.example.backend.service;

import com.example.backend.enums.AssetType;
import com.example.backend.models.AddressBalance;
import com.example.backend.models.Asset;
import com.example.backend.models.Price;
import com.example.backend.models.User;
import com.example.backend.repository.AddressBalanceRepository;
import com.example.backend.repository.PriceRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PortfolioService {
    private final AddressBalanceRepository balances;
    private final PriceRepository prices;
    private final UserRepository users;

    @Value("${app.default.currency:USD}")
    private String defaultCurrency;

    public PortfolioService(AddressBalanceRepository balances, PriceRepository prices, UserRepository users) {
        this.balances = balances;
        this.prices = prices;
        this.users = users;
    }

    public List<TokenView> tokens(Long userId, String currency, String requesterEmail) {
        assertUserOwnership(userId, requesterEmail);
        String ccy = currency != null ? currency : defaultCurrency;
        List<AddressBalance> rows = balances.findByUserIdAndAssetType(userId, AssetType.FUNGIBLE);
        List<TokenView> out = new ArrayList<>();
        for (AddressBalance b : rows) {
            Asset a = b.getAsset();
            BigDecimal humanQty = normalize(b.getQuantity(), a.getDecimals());
            BigDecimal price = latestPrice(a.getId(), ccy);
            BigDecimal value = price != null ? humanQty.multiply(price, MathContext.DECIMAL64) : null;
            out.add(new TokenView(a.getId(), a.getSymbol(), a.getName(), a.getDecimals(), humanQty, ccy, price, value));
        }
        return out;
    }

    public List<NftView> nfts(Long userId, String requesterEmail) {
        assertUserOwnership(userId, requesterEmail);
        List<AddressBalance> rows = balances.findByUserIdAndAssetType(userId, AssetType.NFT);
        return rows.stream().map(b -> {
            Asset a = b.getAsset();
            BigDecimal qty = normalize(b.getQuantity(), a.getDecimals());
            return new NftView(a.getId(), a.getName(), a.getSymbol(), qty, a.getMetadata());
        }).collect(Collectors.toList());
    }

    public Map<String, Object> summary(Long userId, String currency, String requesterEmail) {
        assertUserOwnership(userId, requesterEmail);
        String ccy = currency != null ? currency : defaultCurrency;
        BigDecimal total = BigDecimal.ZERO;
        for (TokenView t : tokens(userId, ccy, requesterEmail)) {
            if (t.value() != null)
                total = total.add(t.value());
        }
        return Map.of(
                "currency", ccy,
                "totalValue", total);
    }

    public Map<String, Object> counts(Long userId, String requesterEmail) {
    assertUserOwnership(userId, requesterEmail);
    var tokenAssets = balances.findByUserIdAndAssetType(userId, AssetType.FUNGIBLE)
        .stream().map(b -> b.getAsset().getId()).distinct().count();
    var nftAssets = balances.findByUserIdAndAssetType(userId, AssetType.NFT)
        .stream().map(b -> b.getAsset().getId()).distinct().count();
    return Map.of(
        "tokens", tokenAssets,
        "nfts", nftAssets,
        "total", tokenAssets + nftAssets
    );
    }

    private BigDecimal normalize(BigDecimal raw, Integer decimals) {
        if (raw == null)
            return BigDecimal.ZERO;
        int d = decimals != null ? decimals : 0;
        if (d <= 0)
            return raw;
        return raw.movePointLeft(d);
    }

    private BigDecimal latestPrice(Long assetId, String currency) {
        List<Price> ps = prices.findByAssetIdAndCurrency(assetId, currency);
        if (ps == null || ps.isEmpty())
            return null;
        // Không có trường thời gian sắp xếp, lấy phần tử cuối cùng theo id tăng dần
        return ps.get(ps.size() - 1).getPrice();
    }

    private void assertUserOwnership(Long userId, String requesterEmail) {
        User user = users.findById(userId).orElseThrow(() -> new com.example.backend.controller.ResourceNotFound("User not found: " + userId));
        if (requesterEmail == null || !user.getEmail().equals(requesterEmail)) {
            throw new org.springframework.security.access.AccessDeniedException("Forbidden");
        }
    }

    public record TokenView(Long assetId, String symbol, String name, Integer decimals,
            BigDecimal quantity, String currency, BigDecimal price, BigDecimal value) {
    }

    public record NftView(Long assetId, String name, String symbol, BigDecimal quantity,
            com.fasterxml.jackson.databind.JsonNode metadata) {
    }
}