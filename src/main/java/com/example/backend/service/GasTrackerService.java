package com.example.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class GasTrackerService {
    private final RestTemplate http = new RestTemplate();

    @Value("${app.polygon.gas_station:https://gasstation.polygon.technology/v2}")
    private String polygonGasUrl;

    @Value("${app.etherscan.api_key:}")
    private String etherscanKey;

    @Value("${app.bscscan.api_key:}")
    private String bscscanKey;

    private HttpHeaders headers() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    public Map<String, Object> ethereum() {
        // Etherchain gas oracle (no key)
        String url = "https://www.etherchain.org/api/gasPriceOracle";
        ResponseEntity<JsonNode> resp = http.exchange(url, HttpMethod.GET, new HttpEntity<>(headers()), JsonNode.class);
        JsonNode b = resp.getBody();
        if (b == null) return Map.of("network", "ethereum");
        return Map.of(
                "network", "ethereum",
                "unit", "gwei",
                "safeLow", b.path("safeLow").asDouble(),
                "standard", b.path("standard").asDouble(),
                "fast", b.path("fast").asDouble(),
                "baseFee", b.path("currentBaseFee").asDouble()
        );
    }

    public Map<String, Object> polygon() {
        ResponseEntity<JsonNode> resp = http.exchange(polygonGasUrl, HttpMethod.GET, new HttpEntity<>(headers()), JsonNode.class);
        JsonNode b = resp.getBody();
        if (b == null) return Map.of("network", "polygon");
        return Map.of(
                "network", "polygon",
                "unit", "gwei",
                "safeLow", b.path("safeLow").path("maxPriorityFee").asDouble(),
                "standard", b.path("standard").path("maxPriorityFee").asDouble(),
                "fast", b.path("fast").path("maxPriorityFee").asDouble(),
                "estimatedBaseFee", b.path("estimatedBaseFee").asDouble()
        );
    }

    public Map<String, Object> bnb() {
        String url = "https://api.bscscan.com/api?module=gastracker&action=gasoracle" + (bscscanKey.isBlank() ? "" : ("&apikey=" + bscscanKey));
        ResponseEntity<JsonNode> resp = http.exchange(url, HttpMethod.GET, new HttpEntity<>(headers()), JsonNode.class);
        JsonNode b = resp.getBody();
        if (b == null || !"1".equals(b.path("status").asText())) return Map.of("network", "bnb");
        JsonNode r = b.path("result");
        return Map.of(
                "network", "bnb",
                "unit", "gwei",
                "safeLow", r.path("SafeGasPrice").asDouble(),
                "standard", r.path("ProposeGasPrice").asDouble(),
                "fast", r.path("FastGasPrice").asDouble()
        );
    }

    public Map<String, Object> solana(com.example.backend.integration.HeliusClient helius) {
        JsonNode fees = helius.getRecentPrioritizationFees();
        // The response returns a list of recent fees. We'll provide a simple aggregation.
        double avg = 0.0;
        int count = 0;
        if (fees != null && fees.get("result") != null) {
            for (JsonNode n : fees.get("result")) {
                avg += n.path("prioritizationFee").asDouble(0.0);
                count++;
            }
        }
        double avgFee = count == 0 ? 0.0 : avg / count;
        return Map.of(
                "network", "solana",
                "unit", "microlamportsPerCU",
                "average", avgFee
        );
    }
}