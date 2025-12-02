package com.example.backend.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.Map;

@Component
public class HeliusClient {
    private final RestTemplate http = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String rpcUrl;
    private final String apiKey;

    public HeliusClient(@Value("${app.helius.rpc_url}") String rpcUrl,
                        @Value("${app.helius.api_key:}") String apiKey) {
        this.rpcUrl = rpcUrl;
        this.apiKey = apiKey;
    }

    private String endpoint() {
        if (rpcUrl.contains("?")) return rpcUrl + "&api-key=" + apiKey;
        return rpcUrl + "?api-key=" + apiKey;
    }

    private ResponseEntity<JsonNode> rpc(String method, Object params) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> payload = Map.of(
                "jsonrpc", "2.0",
                "id", 1,
                "method", method,
                "params", params
        );
        return http.exchange(endpoint(), HttpMethod.POST, new HttpEntity<>(payload, headers), JsonNode.class);
    }

    public BigDecimal getNativeBalance(String address) {
        ResponseEntity<JsonNode> resp = rpc("getBalance", List.of(address));
        JsonNode res = resp.getBody();
        if (res == null || res.get("result") == null) return BigDecimal.ZERO;
        return new BigDecimal(res.get("result").path("value").asText("0"));
    }

    public record SplTokenBalance(String mint, int decimals, BigDecimal amount) {}

    public List<SplTokenBalance> getSplTokenBalances(String owner) {
        // getTokenAccountsByOwner with jsonParsed to read tokenAmount
        ResponseEntity<JsonNode> resp = rpc("getTokenAccountsByOwner", List.of(owner, Map.of(
                "programId", "TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA"),
                Map.of("encoding", "jsonParsed")
        ));
        JsonNode res = resp.getBody();
        List<SplTokenBalance> out = new ArrayList<>();
        if (res != null && res.get("result") != null) {
            for (JsonNode v : res.get("result").path("value")) {
                JsonNode info = v.path("account").path("data").path("parsed").path("info");
                String mint = info.path("mint").asText();
                JsonNode ta = info.path("tokenAmount");
                int decimals = ta.path("decimals").asInt(9);
                BigDecimal amt = new BigDecimal(ta.path("amount").asText("0"));
                out.add(new SplTokenBalance(mint, decimals, amt));
            }
        }
        return out;
    }

    public JsonNode getRecentPrioritizationFees() {
        ResponseEntity<JsonNode> resp = rpc("getRecentPrioritizationFees", List.of());
        return resp.getBody();
    }
}