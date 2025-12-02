package com.example.backend.controller;

import com.example.backend.models.Alert;
import com.example.backend.service.AlertService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AlertController {
    private final AlertService alerts;

    public AlertController(AlertService alerts) {
        this.alerts = alerts;
    }

    @GetMapping("/api/users/{userId}/alerts")
    public List<Alert> list(@PathVariable Long userId, Authentication auth) {
        return alerts.listByUser(userId, auth != null ? auth.getName() : null);
    }

    public record CreateAlertRequest(String name, JsonNode rule, Boolean enabled) {}

    @PostMapping("/api/users/{userId}/alerts")
    public Alert create(@PathVariable Long userId, @RequestBody CreateAlertRequest req, Authentication auth) {
        return alerts.create(userId, req.name(), req.rule(), req.enabled(), auth != null ? auth.getName() : null);
    }

    public record UpdateAlertRequest(String name, JsonNode rule, Boolean enabled) {}

    @PutMapping("/api/alerts/{alertId}")
    public Alert update(@PathVariable Long alertId, @RequestBody UpdateAlertRequest req, Authentication auth) {
        return alerts.update(alertId, req.name(), req.rule(), req.enabled(), auth != null ? auth.getName() : null);
    }

    @DeleteMapping("/api/alerts/{alertId}")
    public void delete(@PathVariable Long alertId, Authentication auth) {
        alerts.delete(alertId, auth != null ? auth.getName() : null);
    }
}