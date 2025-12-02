package com.example.backend.controller;

import com.example.backend.models.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.DefaultIntegrationService;
import com.example.backend.service.PortfolioService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/me")
public class MeController {
    private final UserRepository users;
    private final PortfolioService portfolioService;
    private final DefaultIntegrationService integrationService;

    public MeController(UserRepository users, PortfolioService portfolioService, DefaultIntegrationService integrationService) {
        this.users = users;
        this.portfolioService = portfolioService;
        this.integrationService = integrationService;
    }

    @GetMapping
    public User me(Authentication auth) {
        return currentUser(auth);
    }

    @GetMapping("/portfolio/tokens")
    public List<PortfolioService.TokenView> myTokens(@RequestParam(required = false) String currency, Authentication auth) {
        User u = currentUser(auth);
        String email = auth != null ? auth.getName() : null;
        return portfolioService.tokens(u.getId(), currency, email);
    }

    @GetMapping("/portfolio/nfts")
    public List<PortfolioService.NftView> myNfts(Authentication auth) {
        User u = currentUser(auth);
        String email = auth != null ? auth.getName() : null;
        return portfolioService.nfts(u.getId(), email);
    }

    @GetMapping("/portfolio/summary")
    public Map<String, Object> mySummary(@RequestParam(required = false) String currency, Authentication auth) {
        User u = currentUser(auth);
        String email = auth != null ? auth.getName() : null;
        return portfolioService.summary(u.getId(), currency, email);
    }

    @GetMapping("/portfolio/counts")
    public Map<String, Object> myCounts(Authentication auth) {
        User u = currentUser(auth);
        String email = auth != null ? auth.getName() : null;
        return portfolioService.counts(u.getId(), email);
    }

    @PostMapping("/balances/refresh")
    public Map<String, Object> refreshMyBalances(Authentication auth) {
        User u = currentUser(auth);
        String email = auth != null ? auth.getName() : null;
        return integrationService.refreshUserBalances(u.getId(), email);
    }

    private User currentUser(Authentication auth) {
        String email = auth != null ? auth.getName() : null;
        if (email == null) {
            throw new org.springframework.security.access.AccessDeniedException("Forbidden: unauthenticated");
        }
        return users.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("User not found: " + email));
    }
}