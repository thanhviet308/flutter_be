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

import java.util.List;
import java.util.StringJoiner;

@Component
public class CoinGeckoClient {
    private final RestTemplate http = new RestTemplate();
    private final String baseUrl;

    public CoinGeckoClient(@Value("${app.coingecko.base_url}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    private HttpHeaders headers() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }

    public JsonNode simplePrice(List<String> ids, List<String> vsCurrencies) {
        StringJoiner idsJoin = new StringJoiner(",");
        ids.forEach(idsJoin::add);
        StringJoiner vsJoin = new StringJoiner(",");
        vsCurrencies.forEach(vsJoin::add);
        String url = String.format("%s/simple/price?ids=%s&vs_currencies=%s&include_24hr_change=true", baseUrl, idsJoin, vsJoin);
        ResponseEntity<JsonNode> resp = http.exchange(url, HttpMethod.GET, new HttpEntity<>(headers()), JsonNode.class);
        return resp.getBody();
    }

    public JsonNode tokenPrices(String chainSlug, List<String> contracts, List<String> vsCurrencies) {
        StringJoiner contractsJoin = new StringJoiner(",");
        contracts.forEach(contractsJoin::add);
        StringJoiner vsJoin = new StringJoiner(",");
        vsCurrencies.forEach(vsJoin::add);
        String url = String.format("%s/simple/token_price/%s?contract_addresses=%s&vs_currencies=%s&include_24hr_change=true",
                baseUrl, chainSlug, contractsJoin, vsJoin);
        ResponseEntity<JsonNode> resp = http.exchange(url, HttpMethod.GET, new HttpEntity<>(headers()), JsonNode.class);
        return resp.getBody();
    }

    /**
     * Fetch market data list from CoinGecko.
     * Docs: /coins/markets
     * Example: /coins/markets?vs_currency=usd&order=market_cap_desc&per_page=50&page=1&sparkline=true&price_change_percentage=24h
     */
    public JsonNode markets(String vsCurrency, Integer perPage, Integer page, Boolean sparkline,
                            String order, String priceChangePercentage) {
        String vc = (vsCurrency == null ? "usd" : vsCurrency).toLowerCase();
        int pp = (perPage == null || perPage <= 0) ? 50 : Math.min(perPage, 250);
        int pg = (page == null || page <= 0) ? 1 : page;
        boolean sp = sparkline != null && sparkline;
        String ord = (order == null || order.isBlank()) ? "market_cap_desc" : order;
        String pcp = (priceChangePercentage == null || priceChangePercentage.isBlank()) ? "24h" : priceChangePercentage;
        String url = String.format(
                "%s/coins/markets?vs_currency=%s&order=%s&per_page=%d&page=%d&sparkline=%s&price_change_percentage=%s",
                baseUrl, vc, ord, pp, pg, sp, pcp);
        ResponseEntity<JsonNode> resp = http.exchange(url, HttpMethod.GET, new HttpEntity<>(headers()), JsonNode.class);
        return resp.getBody();
    }

    /**
     * Lấy danh sách tất cả asset platforms (blockchain networks) từ CoinGecko
     * Endpoint: GET /asset_platforms
     * Trả về danh sách các blockchain mà CoinGecko hỗ trợ
     */
    public JsonNode assetPlatforms() {
        String url = String.format("%s/asset_platforms", baseUrl);
        ResponseEntity<JsonNode> resp = http.exchange(url, HttpMethod.GET, new HttpEntity<>(headers()), JsonNode.class);
        return resp.getBody();
    }
}