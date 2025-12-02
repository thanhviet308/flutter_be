package com.example.backend.integration;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class MoralisClient {
    private final RestTemplate http = new RestTemplate();
    private final String baseUrl;
    private final String apiKey;

    public MoralisClient(
            @Value("${app.moralis.base_url}") String baseUrl,
            @Value("${app.moralis.api_key:}") String apiKey) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
    }

    private HttpHeaders headers() {
        HttpHeaders h = new HttpHeaders();
        h.set("X-API-Key", apiKey);
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    public BigDecimal getNativeBalance(String chainHex, String address) {
        String url = String.format("%s/%s/balance?chain=%s", baseUrl, address, chainHex);
        ResponseEntity<JsonNode> resp = http.exchange(url, HttpMethod.GET, new HttpEntity<>(headers()), JsonNode.class);
        JsonNode body = resp.getBody();
        if (body == null || body.get("balance") == null) return BigDecimal.ZERO;
        return new BigDecimal(body.get("balance").asText());
    }

    public record Erc20Balance(String tokenAddress, String symbol, String name, int decimals, BigDecimal balance) {}

    public List<Erc20Balance> getErc20Balances(String chainHex, String address) {
        String url = String.format("%s/%s/erc20?chain=%s", baseUrl, address, chainHex);
        ResponseEntity<JsonNode> resp = http.exchange(url, HttpMethod.GET, new HttpEntity<>(headers()), JsonNode.class);
        JsonNode arr = resp.getBody();
        List<Erc20Balance> out = new ArrayList<>();
        if (arr != null && arr.isArray()) {
            for (JsonNode n : arr) {
                String tokenAddr = n.path("token_address").asText();
                String symbol = n.path("symbol").asText();
                String name = n.path("name").asText();
                int decimals = n.path("decimals").asInt(18);
                BigDecimal bal = new BigDecimal(n.path("balance").asText("0"));
                out.add(new Erc20Balance(tokenAddr, symbol, name, decimals, bal));
            }
        }
        return out;
    }

    /**
     * Lấy giá token từ Moralis Price API
     * GET /token/{tokenAddress}/price?chain={chainHex}
     * Returns: Map với "price" (USD) và "priceChange24h" (0.0 vì Moralis không có)
     */
    public java.util.Map<String, Double> getTokenPrice(String tokenAddress, String chainHex) {
        try {
            String url = String.format("%s/token/%s/price?chain=%s", baseUrl, tokenAddress, chainHex);
            ResponseEntity<JsonNode> resp = http.exchange(url, HttpMethod.GET, new HttpEntity<>(headers()), JsonNode.class);
            JsonNode body = resp.getBody();
            if (body != null && body.has("usdPrice")) {
                double price = body.get("usdPrice").asDouble(0.0);
                if (price > 0) {
                    java.util.Map<String, Double> result = new java.util.HashMap<>();
                    result.put("price", price);
                    result.put("priceChange24h", 0.0); // Moralis không có 24h change, sẽ lấy từ CoinGecko
                    return result;
                }
            }
            return null;
        } catch (Exception e) {
            // Token không có giá hoặc lỗi API, return null
            return null;
        }
    }
}