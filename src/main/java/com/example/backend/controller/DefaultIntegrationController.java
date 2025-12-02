package com.example.backend.controller;

import com.example.backend.integration.HeliusClient;
import com.example.backend.service.DefaultIntegrationService;
import com.example.backend.service.GasTrackerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/integrations/default")
public class DefaultIntegrationController {
    private final DefaultIntegrationService integrationService;
    private final GasTrackerService gasService;
    private final HeliusClient helius;

    public DefaultIntegrationController(DefaultIntegrationService integrationService, GasTrackerService gasService, HeliusClient helius) {
        this.integrationService = integrationService;
        this.gasService = gasService;
        this.helius = helius;
    }

    @GetMapping("/gas")
    public ResponseEntity<Map<String, Object>> gas() {
        Map<String, Object> payload = Map.of(
                "ethereum", gasService.ethereum(),
                "bnb", gasService.bnb(),
                "polygon", gasService.polygon(),
                "solana", gasService.solana(helius)
        );
        return ResponseEntity.ok(payload);
    }
}