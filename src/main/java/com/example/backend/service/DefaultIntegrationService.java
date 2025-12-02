package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.enums.AssetType;
import com.example.backend.integration.CoinGeckoClient;
import com.example.backend.integration.HeliusClient;
import com.example.backend.integration.MoralisClient;
import com.example.backend.models.*;
import com.example.backend.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DefaultIntegrationService {
    private final AddressRepository addressRepo;
    private final AssetRepository assetRepo;
    private final AddressBalanceRepository balanceRepo;
    private final UserRepository userRepo;
    private final PriceRepository priceRepo;
    private final MoralisClient moralis;
    private final HeliusClient helius;
    private final CoinGeckoClient gecko;

    public DefaultIntegrationService(AddressRepository addressRepo,
            AssetRepository assetRepo,
            AddressBalanceRepository balanceRepo,
            UserRepository userRepo,
            PriceRepository priceRepo,
            MoralisClient moralis,
            HeliusClient helius,
            CoinGeckoClient gecko) {
        this.addressRepo = addressRepo;
        this.assetRepo = assetRepo;
        this.balanceRepo = balanceRepo;
        this.userRepo = userRepo;
        this.priceRepo = priceRepo;
        this.moralis = moralis;
        this.helius = helius;
        this.gecko = gecko;
    }

    public Map<String, Object> refreshUserBalances(Long userId, String requesterEmail) {
        User user = userRepo.findById(userId).orElseThrow(() -> new ResourceNotFound("User not found: " + userId));
        assertUserOwnership(user, requesterEmail);
        List<Address> addrs = addressRepo.findByWalletUserId(userId);
        int updated = 0;
        Map<String, Integer> byNetwork = new HashMap<>();
        List<Map<String, String>> errors = new ArrayList<>();
        for (Address addr : addrs) {
            Network net = addr.getNetwork();
            String netName = net.getName();
            try {
                if (isSolana(netName) || (net.getChainId() != null && net.getChainId() == 0L)) {
                    updated += refreshSolanaAddress(addr);
                    byNetwork.put("solana", byNetwork.getOrDefault("solana", 0) + 1);
                } else if (net.getChainId() != null) {
                    long cid = net.getChainId();
                    if (cid == 1L) {
                        updated += refreshEvmAddress(addr, "0x1", "ethereum", "ethereum");
                        byNetwork.put("ethereum", byNetwork.getOrDefault("ethereum", 0) + 1);
                    } else if (cid == 56L) {
                        updated += refreshEvmAddress(addr, "0x38", "binance-smart-chain", "binancecoin");
                        byNetwork.put("bnb", byNetwork.getOrDefault("bnb", 0) + 1);
                    } else if (cid == 137L) {
                        // CoinGecko native coin ID cho Polygon là "matic-network"
                        updated += refreshEvmAddress(addr, "0x89", "polygon-pos", "matic-network");
                        byNetwork.put("polygon", byNetwork.getOrDefault("polygon", 0) + 1);
                    }
                }
            } catch (Exception ex) {
                errors.add(Map.of(
                        "address", addr.getAddress(),
                        "network", netName == null ? "" : netName,
                        "error",
                        ex.getClass().getSimpleName() + ": " + (ex.getMessage() == null ? "" : ex.getMessage())));
            }
        }
        return Map.of(
                "addressesProcessed", addrs.size(),
                "balancesUpdated", updated,
                "byNetwork", byNetwork,
                "errors", errors);
    }

    private int refreshEvmAddress(Address addr, String chainHex, String geckoChainSlug, String geckoNativeId) {
        int count = 0;
        // Native
        BigDecimal nativeBal = moralis.getNativeBalance(chainHex, addr.getAddress());
        Asset nativeAsset = resolveOrCreateNativeAsset(addr.getNetwork(), 18, addr.getNetwork().getNativeSymbol(),
                addr.getNetwork().getName());
        upsertBalance(addr, nativeAsset, nativeBal);
        upsertSimplePrice(nativeAsset, geckoNativeId, List.of("usd", "vnd"));
        count++;

        // ERC20s
        List<MoralisClient.Erc20Balance> tokens = moralis.getErc20Balances(chainHex, addr.getAddress());
        List<String> contracts = new ArrayList<>();
        Map<String, Asset> assetByContract = new HashMap<>();
        for (MoralisClient.Erc20Balance t : tokens) {
            Asset a = resolveOrCreateTokenAsset(addr.getNetwork(), t.tokenAddress(), t.symbol(), t.name(), t.decimals(),
                    "ERC20");
            upsertBalance(addr, a, t.balance());
            contracts.add(t.tokenAddress());
            assetByContract.put(t.tokenAddress().toLowerCase(), a);
            count++;
        }
        if (!contracts.isEmpty()) {
            JsonNode prices = gecko.tokenPrices(geckoChainSlug, contracts, List.of("usd", "vnd"));
            if (prices != null && prices.isObject()) {
                Iterator<String> fields = prices.fieldNames();
                while (fields.hasNext()) {
                    String contract = fields.next();
                    JsonNode p = prices.get(contract);
                    Asset a = assetByContract.get(contract.toLowerCase());
                    if (a == null)
                        continue;
                    if (p.has("usd"))
                        upsertPrice(a, "USD", p.path("usd").decimalValue(), "coingecko");
                    if (p.has("vnd"))
                        upsertPrice(a, "VND", p.path("vnd").decimalValue(), "coingecko");
                }
            }
        }
        return count;
    }

    private int refreshSolanaAddress(Address addr) {
        int count = 0;
        // Native SOL in lamports
        BigDecimal lamports = helius.getNativeBalance(addr.getAddress());
        Asset sol = resolveOrCreateNativeAsset(addr.getNetwork(), 9, "SOL", "Solana");
        upsertBalance(addr, sol, lamports);
        upsertSimplePrice(sol, "solana", List.of("usd", "vnd"));
        count++;

        // SPL tokens
        List<HeliusClient.SplTokenBalance> spls = helius.getSplTokenBalances(addr.getAddress());
        List<String> mints = new ArrayList<>();
        Map<String, Asset> assetByMint = new HashMap<>();
        for (HeliusClient.SplTokenBalance b : spls) {
            Asset a = resolveOrCreateTokenAsset(addr.getNetwork(), b.mint(), null, null, b.decimals(), "SPL");
            upsertBalance(addr, a, b.amount());
            mints.add(b.mint());
            assetByMint.put(b.mint().toLowerCase(), a);
            count++;
        }
        if (!mints.isEmpty()) {
            JsonNode prices = gecko.tokenPrices("solana", mints, List.of("usd", "vnd"));
            if (prices != null && prices.isObject()) {
                Iterator<String> fields = prices.fieldNames();
                while (fields.hasNext()) {
                    String mint = fields.next();
                    JsonNode p = prices.get(mint);
                    Asset a = assetByMint.get(mint.toLowerCase());
                    if (a == null)
                        continue;
                    if (p.has("usd"))
                        upsertPrice(a, "USD", p.path("usd").decimalValue(), "coingecko");
                    if (p.has("vnd"))
                        upsertPrice(a, "VND", p.path("vnd").decimalValue(), "coingecko");
                }
            }
        }
        return count;
    }

    private void upsertSimplePrice(Asset asset, String geckoId, List<String> currencies) {
        JsonNode prices = gecko.simplePrice(List.of(geckoId), currencies);
        if (prices == null || prices.get(geckoId) == null)
            return;
        JsonNode p = prices.get(geckoId);
        if (p.has("usd"))
            upsertPrice(asset, "USD", p.path("usd").decimalValue(), "coingecko");
        if (p.has("vnd"))
            upsertPrice(asset, "VND", p.path("vnd").decimalValue(), "coingecko");
    }

    private void upsertBalance(Address addr, Asset asset, BigDecimal quantity) {
        AddressBalance existing = balanceRepo.findByAddressIdAndAssetId(addr.getId(), asset.getId());
        AddressBalance b = existing == null ? AddressBalance.builder().address(addr).asset(asset).build() : existing;
        b.setQuantity(quantity);
        balanceRepo.save(b);
    }

    private void upsertPrice(Asset asset, String ccy, BigDecimal price, String source) {
        List<Price> existing = priceRepo.findByAssetIdAndCurrency(asset.getId(), ccy);
        Price p = existing.isEmpty() ? Price.builder().asset(asset).currency(ccy).build() : existing.get(0);
        p.setPrice(price);
        p.setSource(source);
        p.setAsOf(OffsetDateTime.now());
        priceRepo.save(p);
    }

    private Asset resolveOrCreateNativeAsset(Network network, int decimals, String symbol, String name) {
        Optional<Asset> existing = assetRepo.findByNetworkIdAndContractAddrAndIsNative(network.getId(), null, true);
        if (existing.isPresent())
            return existing.get();
        Asset a = Asset.builder()
                .network(network)
                .assetType(AssetType.FUNGIBLE)
                .contractAddr(null)
                .symbol(symbol)
                .name(name)
                .decimals(decimals)
                .tokenStandard(null)
                .isNative(true)
                .build();
        return assetRepo.save(a);
    }

    private Asset resolveOrCreateTokenAsset(Network network, String contract, String symbol, String name, int decimals,
            String standard) {
        Optional<Asset> existing = assetRepo.findByNetworkIdAndContractAddrAndIsNative(network.getId(), contract,
                false);
        if (existing.isPresent())
            return existing.get();
        Asset a = Asset.builder()
                .network(network)
                .assetType(AssetType.FUNGIBLE)
                .contractAddr(contract)
                .symbol(symbol)
                .name(name)
                .decimals(decimals)
                .tokenStandard(standard)
                .isNative(false)
                .build();
        return assetRepo.save(a);
    }

    private void assertUserOwnership(User user, String requesterEmail) {
        if (requesterEmail == null || !Objects.equals(requesterEmail, user.getEmail())) {
            throw new org.springframework.security.access.AccessDeniedException("Forbidden: not resource owner");
        }
    }

    private boolean isSolana(String name) {
        return name != null && name.toLowerCase().contains("solana");
    }

    // Retained name-based checks for backward compatibility in other call sites, if
    // any
}