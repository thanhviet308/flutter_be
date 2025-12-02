package com.example.backend.controller;

import com.example.backend.enums.NetworkType;
import com.example.backend.integration.CoinGeckoClient;
import com.example.backend.models.Network;
import com.example.backend.repository.NetworkRepository;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/networks")
public class NetworkController {
        private final NetworkRepository networks;
        private final CoinGeckoClient coinGecko;

        public NetworkController(NetworkRepository networks, CoinGeckoClient coinGecko) {
                this.networks = networks;
                this.coinGecko = coinGecko;
        }

        @GetMapping
        public List<Network> list() {
                List<Network> all = networks.findAll();

                // Cập nhật logo cho các mạng chưa có logo
                boolean needUpdate = false;
                for (Network network : all) {
                        if (network.getLogoUrl() == null || network.getLogoUrl().isEmpty()) {
                                String logoUrl = _getLogoUrlForNetwork(network.getName(), network.getChainId());
                                if (!logoUrl.isEmpty()) {
                                        network.setLogoUrl(logoUrl);
                                        networks.save(network);
                                        needUpdate = true;
                                }
                        }
                }
                if (needUpdate) {
                        all = networks.findAll(); // Refresh sau khi update
                }

                if (all.isEmpty()) {
                        // Tạo danh sách mạng blockchain phổ biến
                        Network eth = Network.builder()
                                        .name("Ethereum")
                                        .chainId(1L)
                                        .networkType(NetworkType.MAINNET)
                                        .nativeSymbol("ETH")
                                        .explorerBaseurl("https://etherscan.io")
                                        .logoUrl("https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/ethereum/info/logo.png")
                                        .build();
                        Network bnb = Network.builder()
                                        .name("BNB Smart Chain")
                                        .chainId(56L)
                                        .networkType(NetworkType.MAINNET)
                                        .nativeSymbol("BNB")
                                        .explorerBaseurl("https://bscscan.com")
                                        .logoUrl("https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/smartchain/info/logo.png")
                                        .build();
                        Network polygon = Network.builder()
                                        .name("Polygon")
                                        .chainId(137L)
                                        .networkType(NetworkType.MAINNET)
                                        .nativeSymbol("MATIC")
                                        .explorerBaseurl("https://polygonscan.com")
                                        .logoUrl("https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/polygon/info/logo.png")
                                        .build();
                        Network sol = Network.builder()
                                        .name("Solana")
                                        .chainId(0L)
                                        .networkType(NetworkType.MAINNET)
                                        .nativeSymbol("SOL")
                                        .explorerBaseurl("https://solscan.io")
                                        .logoUrl("https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/solana/info/logo.png")
                                        .build();
                        Network avax = Network.builder()
                                        .name("Avalanche")
                                        .chainId(43114L)
                                        .networkType(NetworkType.MAINNET)
                                        .nativeSymbol("AVAX")
                                        .explorerBaseurl("https://snowtrace.io")
                                        .logoUrl("https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/avalanchec/info/logo.png")
                                        .build();
                        Network arb = Network.builder()
                                        .name("Arbitrum")
                                        .chainId(42161L)
                                        .networkType(NetworkType.MAINNET)
                                        .nativeSymbol("ETH")
                                        .explorerBaseurl("https://arbiscan.io")
                                        .logoUrl("https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/arbitrum/info/logo.png")
                                        .build();
                        Network opt = Network.builder()
                                        .name("Optimism")
                                        .chainId(10L)
                                        .networkType(NetworkType.MAINNET)
                                        .nativeSymbol("ETH")
                                        .explorerBaseurl("https://optimistic.etherscan.io")
                                        .logoUrl("https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/optimism/info/logo.png")
                                        .build();
                        Network base = Network.builder()
                                        .name("Base")
                                        .chainId(8453L)
                                        .networkType(NetworkType.MAINNET)
                                        .nativeSymbol("ETH")
                                        .explorerBaseurl("https://basescan.org")
                                        .logoUrl("https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/base/info/logo.png")
                                        .build();
                        Network ftm = Network.builder()
                                        .name("Fantom")
                                        .chainId(250L)
                                        .networkType(NetworkType.MAINNET)
                                        .nativeSymbol("FTM")
                                        .explorerBaseurl("https://ftmscan.com")
                                        .logoUrl("https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/fantom/info/logo.png")
                                        .build();
                        networks.saveAll(List.of(eth, bnb, polygon, sol, avax, arb, opt, base, ftm));
                        all = networks.findAll();
                }

                // Tự động sync từ CoinGecko nếu có ít mạng (< 20)
                // Điều này giúp frontend có nhiều lựa chọn hơn
                if (all.size() < 20) {
                        try {
                                syncFromCoinGeckoInternal();
                                all = networks.findAll(); // Refresh sau khi sync
                        } catch (Exception e) {
                                // Nếu sync lỗi, vẫn trả về danh sách hiện có
                        }
                }

                return all;
        }

        /**
         * Internal method để sync từ CoinGecko (không cần endpoint)
         */
        private void syncFromCoinGeckoInternal() {
                JsonNode platforms = coinGecko.assetPlatforms();
                if (platforms == null || !platforms.isArray()) {
                        return;
                }

                for (JsonNode platform : platforms) {
                        try {
                                // CoinGecko trả về chain_identifier (có thể null cho một số platform)
                                JsonNode chainIdentifier = platform.path("chain_identifier");
                                if (chainIdentifier.isNull() || chainIdentifier.isMissingNode()) {
                                        continue; // Skip nếu không có chain_identifier
                                }

                                Long chainId = chainIdentifier.asLong();
                                String name = platform.path("name").asText();
                                String shortname = platform.path("shortname").asText("");

                                // Kiểm tra xem đã tồn tại chưa
                                if (networks.findByNetworkTypeAndChainId(NetworkType.MAINNET, chainId).isPresent()) {
                                        continue;
                                }

                                // Lấy native symbol từ shortname, nếu không có thì dùng từ name
                                String symbol = shortname.isEmpty() ? "ETH" : shortname;

                                // CoinGecko không có explorer URL trong asset_platforms, để trống
                                String explorerUrl = "";

                                // Lấy logo URL từ CoinGecko asset_platforms
                                // CoinGecko trả về image object với small, thumb, large
                                String logoUrl = "";
                                JsonNode image = platform.path("image");
                                if (!image.isNull() && !image.isMissingNode()) {
                                        // Thử lấy small trước, nếu không có thì lấy thumb
                                        logoUrl = image.path("small").asText("");
                                        if (logoUrl.isEmpty()) {
                                                logoUrl = image.path("thumb").asText("");
                                        }
                                        if (logoUrl.isEmpty()) {
                                                logoUrl = image.path("large").asText("");
                                        }
                                }
                                // Nếu vẫn không có, dùng Trust Wallet Assets API dựa trên tên mạng
                                if (logoUrl.isEmpty()) {
                                        String chainName = _getTrustWalletChainName(name, chainId);
                                        if (!chainName.isEmpty()) {
                                                logoUrl = String.format(
                                                                "https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/%s/info/logo.png",
                                                                chainName);
                                        }
                                }

                                Network network = Network.builder()
                                                .name(name)
                                                .chainId(chainId)
                                                .networkType(NetworkType.MAINNET)
                                                .nativeSymbol(symbol)
                                                .explorerBaseurl(explorerUrl)
                                                .logoUrl(logoUrl)
                                                .build();

                                networks.save(network);
                        } catch (Exception e) {
                                // Skip nếu có lỗi với platform này
                        }
                }
        }

        @PostMapping
        public ResponseEntity<Network> create(@RequestBody CreateNetwork req) {
                Network n = Network.builder()
                                .name(req.name())
                                .chainId(req.chainId())
                                .networkType(req.networkType())
                                .nativeSymbol(req.nativeSymbol())
                                .explorerBaseurl(req.explorerBaseurl())
                                .build();
                Network saved = networks.save(n);
                return ResponseEntity.created(URI.create("/api/networks/" + saved.getId())).body(saved);
        }

        /**
         * Sync networks từ CoinGecko API
         * Endpoint này sẽ lấy danh sách tất cả asset platforms từ CoinGecko và lưu vào
         * DB
         */
        @PostMapping("/sync")
        public ResponseEntity<Map<String, Object>> syncFromCoinGecko() {
                JsonNode platforms = coinGecko.assetPlatforms();
                int added = 0;
                int skipped = 0;
                int total = 0;

                if (platforms != null && platforms.isArray()) {
                        total = platforms.size();
                        for (JsonNode platform : platforms) {
                                try {
                                        // CoinGecko trả về chain_identifier (có thể null cho một số platform)
                                        JsonNode chainIdentifier = platform.path("chain_identifier");
                                        if (chainIdentifier.isNull() || chainIdentifier.isMissingNode()) {
                                                skipped++;
                                                continue; // Skip nếu không có chain_identifier
                                        }

                                        Long chainId = chainIdentifier.asLong();
                                        String name = platform.path("name").asText();
                                        String shortname = platform.path("shortname").asText("");

                                        // Kiểm tra xem đã tồn tại chưa
                                        if (networks.findByNetworkTypeAndChainId(NetworkType.MAINNET, chainId)
                                                        .isPresent()) {
                                                skipped++;
                                                continue;
                                        }

                                        // Lấy native symbol từ shortname, nếu không có thì dùng từ name
                                        String symbol = shortname.isEmpty() ? "ETH" : shortname;

                                        // CoinGecko không có explorer URL trong asset_platforms, để trống
                                        String explorerUrl = "";

                                        // Lấy logo URL từ CoinGecko asset_platforms
                                        String logoUrl = "";
                                        JsonNode image = platform.path("image");
                                        if (!image.isNull() && !image.isMissingNode()) {
                                                // Thử lấy small trước, nếu không có thì lấy thumb
                                                logoUrl = image.path("small").asText("");
                                                if (logoUrl.isEmpty()) {
                                                        logoUrl = image.path("thumb").asText("");
                                                }
                                                if (logoUrl.isEmpty()) {
                                                        logoUrl = image.path("large").asText("");
                                                }
                                        }
                                        // Nếu vẫn không có, dùng Trust Wallet Assets API dựa trên tên mạng
                                        if (logoUrl.isEmpty()) {
                                                String chainName = _getTrustWalletChainName(name, chainId);
                                                if (!chainName.isEmpty()) {
                                                        logoUrl = String.format(
                                                                        "https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/%s/info/logo.png",
                                                                        chainName);
                                                }
                                        }

                                        Network network = Network.builder()
                                                        .name(name)
                                                        .chainId(chainId)
                                                        .networkType(NetworkType.MAINNET)
                                                        .nativeSymbol(symbol)
                                                        .explorerBaseurl(explorerUrl)
                                                        .logoUrl(logoUrl)
                                                        .build();

                                        networks.save(network);
                                        added++;
                                } catch (Exception e) {
                                        skipped++;
                                }
                        }
                }

                return ResponseEntity.ok(Map.of(
                                "message", "Sync completed from CoinGecko",
                                "added", added,
                                "skipped", skipped,
                                "total", total));
        }

        /**
         * Lấy logo URL cho một mạng dựa trên tên và chainId
         */
        private String _getLogoUrlForNetwork(String name, Long chainId) {
                String chainName = _getTrustWalletChainName(name, chainId);
                if (!chainName.isEmpty()) {
                        return String.format(
                                        "https://raw.githubusercontent.com/trustwallet/assets/master/blockchains/%s/info/logo.png",
                                        chainName);
                }
                return "";
        }

        /**
         * Map tên mạng và chainId sang tên chain trong Trust Wallet Assets
         */
        private String _getTrustWalletChainName(String name, Long chainId) {
                String lowerName = name.toLowerCase();
                // Mapping các mạng phổ biến
                if (chainId == 1L || lowerName.contains("ethereum"))
                        return "ethereum";
                if (chainId == 56L || lowerName.contains("bnb") || lowerName.contains("binance"))
                        return "smartchain";
                if (chainId == 137L || lowerName.contains("polygon"))
                        return "polygon";
                if (chainId == 0L || lowerName.contains("solana"))
                        return "solana";
                if (chainId == 43114L || lowerName.contains("avalanche"))
                        return "avalanchec";
                if (chainId == 42161L || lowerName.contains("arbitrum"))
                        return "arbitrum";
                if (chainId == 10L || lowerName.contains("optimism"))
                        return "optimism";
                if (chainId == 8453L || lowerName.contains("base"))
                        return "base";
                if (chainId == 250L || lowerName.contains("fantom"))
                        return "fantom";
                // Fallback: chuyển tên thành format Trust Wallet
                return lowerName.replace(" ", "-").replace("smart-chain", "smartchain").replace("bnb smart chain",
                                "smartchain");
        }

        public record CreateNetwork(
                        @NotBlank String name,
                        @NotNull Long chainId,
                        @NotNull NetworkType networkType,
                        String nativeSymbol,
                        String explorerBaseurl) {
        }
}
