package com.example.backend.controller;

import com.example.backend.models.Transaction;
import com.example.backend.service.TransactionHistoryService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/transactions")
public class TransactionHistoryController {
    private final TransactionHistoryService service;

    public TransactionHistoryController(TransactionHistoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<Transaction> list(@PathVariable Long userId, @RequestParam(required = false) Long networkId, Authentication auth) {
        return service.listByUser(userId, auth != null ? auth.getName() : null, networkId);
    }
}