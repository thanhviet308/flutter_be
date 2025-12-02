package com.example.backend.controller;

import com.example.backend.integration.CoinGeckoClient;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/market")
public class MarketController {
    private final CoinGeckoClient gecko;

    public MarketController(CoinGeckoClient gecko) {
        this.gecko = gecko;
    }

    /**
     * List top coins for market screen. Requires authentication by default via SecurityConfig.
     */
    @GetMapping("/coins")
    public List<Map<String, Object>> coins(
            @RequestParam(required = false, name = "vsCurrency") String vsCurrency,
            @RequestParam(required = false, name = "page") Integer page,
            @RequestParam(required = false, name = "perPage") Integer perPage,
            @RequestParam(required = false, name = "sparkline") Boolean sparkline,
            @RequestParam(required = false, name = "order") String order,
            @RequestParam(required = false, name = "priceChangePercentage") String priceChangePercentage
    ) {
        JsonNode resp = gecko.markets(vsCurrency, perPage, page, sparkline, order, priceChangePercentage);
        List<Map<String, Object>> out = new ArrayList<>();
        if (resp == null || !resp.isArray()) return out;
        for (JsonNode n : resp) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", n.path("id").asText());
            item.put("symbol", n.path("symbol").asText().toUpperCase());
            item.put("name", n.path("name").asText());
            item.put("rank", n.path("market_cap_rank").asInt());
            // prices
            if (n.has("current_price")) item.put("price", n.path("current_price").decimalValue());
            item.put("currency", (vsCurrency == null ? "USD" : vsCurrency.toUpperCase()));
            // percentage changes
            if (n.has("price_change_percentage_24h"))
                item.put("pct24h", n.path("price_change_percentage_24h").asDouble());
            if (n.has("price_change_percentage_7d_in_currency"))
                item.put("pct7d", n.path("price_change_percentage_7d_in_currency").asDouble());
            // sparkline
            List<Double> spark = new ArrayList<>();
            JsonNode sl = n.path("sparkline_in_7d").path("price");
            if (sl.isArray()) {
                for (JsonNode p : sl) spark.add(p.asDouble());
            }
            item.put("sparkline", spark);
            // extra
            item.put("image", n.path("image").asText());
            item.put("high24h", n.path("high_24h").isNumber() ? n.path("high_24h").decimalValue() : BigDecimal.ZERO);
            item.put("low24h", n.path("low_24h").isNumber() ? n.path("low_24h").decimalValue() : BigDecimal.ZERO);
            out.add(item);
        }
        return out;
    }
}