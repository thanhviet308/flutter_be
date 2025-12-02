package com.example.backend.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Component
public class ChainListClient {
    private final RestTemplate http = new RestTemplate();
    private static final String CHAINLIST_API = "https://chainlist.org/api/chains.json";

    private HttpHeaders headers() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    /**
     * Lấy danh sách tất cả chains từ ChainList API
     * ChainList cung cấp danh sách đầy đủ các EVM-compatible chains
     */
    public List<JsonNode> getAllChains() {
        try {
            ResponseEntity<JsonNode> resp = http.exchange(
                    CHAINLIST_API,
                    HttpMethod.GET,
                    new HttpEntity<>(headers()),
                    JsonNode.class);
            JsonNode body = resp.getBody();
            if (body != null && body.isArray()) {
                List<JsonNode> chains = new ArrayList<>();
                for (JsonNode chain : body) {
                    chains.add(chain);
                }
                return chains;
            }
        } catch (Exception e) {
            // Log error nếu cần
        }
        return List.of();
    }

    /**
     * Lấy danh sách chains chỉ MAINNET (loại bỏ testnet)
     */
    public List<JsonNode> getMainnetChains() {
        List<JsonNode> all = getAllChains();
        return all.stream()
                .filter(chain -> {
                    String name = chain.path("name").asText("").toLowerCase();
                    // Loại bỏ testnet
                    return !name.contains("test")
                            && !name.contains("goerli")
                            && !name.contains("sepolia")
                            && !name.contains("mumbai")
                            && !name.contains("bsc testnet")
                            && !name.contains("testnet");
                })
                .toList();
    }
}
