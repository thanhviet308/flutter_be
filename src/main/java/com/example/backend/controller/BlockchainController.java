package com.example.backend.controller;

import com.example.backend.integration.CoinGeckoClient;
import com.example.backend.integration.HeliusClient;
import com.example.backend.integration.MoralisClient;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/blockchain")
public class BlockchainController {
    private final MoralisClient moralis;
    private final HeliusClient helius;
    private final CoinGeckoClient coinGecko;

    public BlockchainController(MoralisClient moralis, HeliusClient helius, CoinGeckoClient coinGecko) {
        this.moralis = moralis;
        this.helius = helius;
        this.coinGecko = coinGecko;
    }

    /**
     * Lấy native balance và ERC20 tokens từ Moralis (EVM chains)
     * GET /api/blockchain/evm/balances?address=0x...&chainHex=0x1
     */
    @GetMapping("/evm/balances")
    public ResponseEntity<Map<String, Object>> getEvmBalances(
            @RequestParam String address,
            @RequestParam String chainHex) {
        try {
            BigDecimal nativeBalance = moralis.getNativeBalance(chainHex, address);
            List<MoralisClient.Erc20Balance> erc20Balances = moralis.getErc20Balances(chainHex, address);

            Map<String, Object> response = new HashMap<>();
            response.put("nativeBalance", nativeBalance.toString());
            
            List<Map<String, Object>> erc20List = new ArrayList<>();
            for (MoralisClient.Erc20Balance balance : erc20Balances) {
                Map<String, Object> token = new HashMap<>();
                token.put("token_address", balance.tokenAddress());
                token.put("symbol", balance.symbol());
                token.put("name", balance.name());
                token.put("decimals", balance.decimals());
                token.put("balance", balance.balance().toString());
                erc20List.add(token);
            }
            response.put("erc20Balances", erc20List);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * Lấy native SOL balance và SPL tokens từ Helius (Solana)
     * GET /api/blockchain/solana/balances?address=...
     */
    @GetMapping("/solana/balances")
    public ResponseEntity<Map<String, Object>> getSolanaBalances(@RequestParam String address) {
        try {
            BigDecimal nativeBalance = helius.getNativeBalance(address);
            List<HeliusClient.SplTokenBalance> splBalances = helius.getSplTokenBalances(address);

            Map<String, Object> response = new HashMap<>();
            response.put("nativeBalance", nativeBalance.toString());

            List<Map<String, Object>> splList = new ArrayList<>();
            for (HeliusClient.SplTokenBalance balance : splBalances) {
                Map<String, Object> token = new HashMap<>();
                token.put("mint", balance.mint());
                token.put("decimals", balance.decimals());
                token.put("amount", balance.amount().toString());
                splList.add(token);
            }
            response.put("splBalances", splList);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * Lấy giá native coin từ CoinGecko
     * GET /api/blockchain/prices/native?chainId=1
     */
    @GetMapping("/prices/native")
    public ResponseEntity<Map<String, Object>> getNativeCoinPrice(@RequestParam Integer chainId) {
        try {
            String coinId = chainIdToCoinGeckoId(chainId);
            if (coinId == null) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", "Chain not supported: " + chainId);
                return ResponseEntity.badRequest().body(error);
            }

            JsonNode priceData = coinGecko.simplePrice(
                    List.of(coinId),
                    List.of("usd")
            );

            if (priceData == null || !priceData.has(coinId)) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", "Price not found for chain: " + chainId);
                return ResponseEntity.status(404).body(error);
            }

            JsonNode coinData = priceData.get(coinId);
            Map<String, Object> response = new HashMap<>();
            response.put("price", coinData.path("usd").asDouble(0.0));
            // CoinGecko trả về usd_24h_change nếu có include_24hr_change=true
            response.put("priceChange24h", coinData.path("usd_24h_change").asDouble(0.0));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * Lấy giá các ERC20 tokens từ Moralis Price API
     * POST /api/blockchain/prices/tokens
     * Body: {"chainId": 1, "addresses": ["0x...", "0x..."]}
     */
    @PostMapping("/prices/tokens")
    public ResponseEntity<Map<String, Map<String, Double>>> getTokenPrices(
            @RequestBody Map<String, Object> request) {
        Integer chainId = (Integer) request.get("chainId");
        @SuppressWarnings("unchecked")
        List<String> addresses = (List<String>) request.get("addresses");
        
        if (chainId == null || addresses == null || addresses.isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "chainId and addresses are required");
            return ResponseEntity.badRequest().body(null);
        }
        try {
            String chainHex = chainIdToHex(chainId);
            Map<String, Map<String, Double>> result = new HashMap<>();

            // Fetch prices from Moralis (parallel requests)
            for (String address : addresses) {
                try {
                    Map<String, Double> priceData = moralis.getTokenPrice(address, chainHex);
                    if (priceData != null && priceData.containsKey("price")) {
                        result.put(address.toLowerCase(), priceData);
                    }
                } catch (Exception e) {
                    // Skip individual token errors
                }
            }

            // Fetch 24h price changes from CoinGecko
            if (!result.isEmpty()) {
                String chainSlug = chainIdToCoinGeckoSlug(chainId);
                if (chainSlug != null) {
                    List<String> tokenAddresses = new ArrayList<>(result.keySet());
                    JsonNode priceChanges = coinGecko.tokenPrices(
                            chainSlug,
                            tokenAddresses,
                            List.of("usd")
                    );

                    if (priceChanges != null) {
                        priceChanges.fieldNames().forEachRemaining(address -> {
                            String addressLower = address.toLowerCase();
                            JsonNode data = priceChanges.get(address);
                            if (result.containsKey(addressLower)) {
                                double priceChange24h = data.path("usd_24h_change").asDouble(0.0);
                                result.get(addressLower).put("priceChange24h", priceChange24h);
                            }
                        });
                    }
                }
            }

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Map<String, Double>> error = new HashMap<>();
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * Lấy giá SOL từ CoinGecko
     * GET /api/blockchain/prices/solana
     */
    @GetMapping("/prices/solana")
    public ResponseEntity<Map<String, Object>> getSolanaPrice() {
        try {
            JsonNode priceData = coinGecko.simplePrice(
                    List.of("solana"),
                    List.of("usd")
            );

            if (priceData == null || !priceData.has("solana")) {
                Map<String, Object> error = new HashMap<>();
                error.put("error", "SOL price not found");
                return ResponseEntity.status(404).body(error);
            }

            JsonNode solData = priceData.get("solana");
            Map<String, Object> response = new HashMap<>();
            response.put("price", solData.path("usd").asDouble(0.0));
            response.put("priceChange24h", solData.path("usd_24h_change").asDouble(0.0));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * Lấy giá SPL tokens từ CoinGecko
     * POST /api/blockchain/prices/spl
     * Body: {"addresses": ["...", "..."]}
     */
    @PostMapping("/prices/spl")
    public ResponseEntity<Map<String, Double>> getSplTokenPrices(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<String> addresses = (List<String>) request.get("addresses");
        
        if (addresses == null || addresses.isEmpty()) {
            Map<String, Double> error = new HashMap<>();
            return ResponseEntity.badRequest().body(error);
        }
        try {
            JsonNode priceData = coinGecko.tokenPrices(
                    "solana",
                    addresses,
                    List.of("usd")
            );

            Map<String, Double> prices = new HashMap<>();
            if (priceData != null) {
                priceData.fieldNames().forEachRemaining(mint -> {
                    String mintLower = mint.toLowerCase();
                    JsonNode data = priceData.get(mint);
                    double price = data.path("usd").asDouble(0.0);
                    if (price > 0) {
                        prices.put(mintLower, price);
                    }
                });
            }

            return ResponseEntity.ok(prices);
        } catch (Exception e) {
            Map<String, Double> error = new HashMap<>();
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * Lấy danh sách asset platforms từ CoinGecko
     * GET /api/blockchain/networks/asset-platforms
     */
    @GetMapping("/networks/asset-platforms")
    public ResponseEntity<JsonNode> getAssetPlatforms() {
        try {
            JsonNode platforms = coinGecko.assetPlatforms();
            return ResponseEntity.ok(platforms);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(500).body(null);
        }
    }

    // Helper methods
    private String chainIdToHex(Integer chainId) {
        return "0x" + Integer.toHexString(chainId);
    }

    private String chainIdToCoinGeckoId(Integer chainId) {
        return switch (chainId) {
            case 1 -> "ethereum";
            case 56 -> "binancecoin";
            case 137 -> "matic-network";
            case 43114 -> "avalanche-2";
            case 250 -> "fantom";
            case 42161 -> "ethereum"; // Arbitrum uses ETH
            case 10 -> "ethereum"; // Optimism uses ETH
            default -> null;
        };
    }

    private String chainIdToCoinGeckoSlug(Integer chainId) {
        return switch (chainId) {
            case 1 -> "ethereum";
            case 56 -> "binance-smart-chain";
            case 137 -> "polygon-pos";
            case 43114 -> "avalanche";
            case 250 -> "fantom";
            case 42161 -> "arbitrum-one";
            case 10 -> "optimistic-ethereum";
            default -> null;
        };
    }
}

