package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.models.Alert;
import com.example.backend.models.User;
import com.example.backend.repository.AlertRepository;
import com.example.backend.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {
    private final AlertRepository alerts;
    private final UserRepository users;

    public AlertService(AlertRepository alerts, UserRepository users) {
        this.alerts = alerts;
        this.users = users;
    }

    public List<Alert> listByUser(Long userId, String requesterEmail) {
        assertUserOwnership(userId, requesterEmail);
        return alerts.findByUserId(userId);
    }

    public Alert create(Long userId, String name, JsonNode rule, Boolean enabled, String requesterEmail) {
        User user = users.findById(userId).orElseThrow(() -> new ResourceNotFound("User not found: " + userId));
        if (requesterEmail == null || !user.getEmail().equals(requesterEmail)) {
            throw new org.springframework.security.access.AccessDeniedException("Forbidden");
        }
        Alert a = new Alert();
        a.setUser(user);
        a.setName(name);
        a.setRule(rule);
        a.setEnabled(enabled != null ? enabled : Boolean.TRUE);
        return alerts.save(a);
    }

    public Alert update(Long alertId, String name, JsonNode rule, Boolean enabled, String requesterEmail) {
        Alert a = alerts.findById(alertId).orElseThrow(() -> new ResourceNotFound("Alert not found: " + alertId));
        assertUserOwnership(a.getUser().getId(), requesterEmail);
        if (name != null) a.setName(name);
        if (rule != null) a.setRule(rule);
        if (enabled != null) a.setEnabled(enabled);
        return alerts.save(a);
    }

    public void delete(Long alertId, String requesterEmail) {
        Alert a = alerts.findById(alertId).orElseThrow(() -> new ResourceNotFound("Alert not found: " + alertId));
        assertUserOwnership(a.getUser().getId(), requesterEmail);
        alerts.delete(a);
    }

    private void assertUserOwnership(Long userId, String requesterEmail) {
        User user = users.findById(userId).orElseThrow(() -> new ResourceNotFound("User not found: " + userId));
        if (requesterEmail == null || !user.getEmail().equals(requesterEmail)) {
            throw new org.springframework.security.access.AccessDeniedException("Forbidden");
        }
    }
}