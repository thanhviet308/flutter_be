package com.example.backend.controller;

import com.example.backend.enums.NetworkType;
import com.example.backend.models.Network;
import com.example.backend.repository.NetworkRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/networks")
public class NetworkController {
    private final NetworkRepository networks;

    public NetworkController(NetworkRepository networks) {
        this.networks = networks;
    }

    @GetMapping
    public List<Network> list() {
        return networks.findAll();
    }

    @PostMapping
    public ResponseEntity<Network> create(@RequestBody CreateNetwork req) {
        Network n = Network.builder()
                .name(req.name())
                .chainId(req.chainId())
                .networkType(req.networkType())
                .nativeSymbol(req.nativeSymbol())
                .explorerBaseurl(req.explorerBaseurl())
                .build();
        Network saved = networks.save(n);
        return ResponseEntity.created(URI.create("/api/networks/" + saved.getId())).body(saved);
    }

    public record CreateNetwork(
            @NotBlank String name,
            @NotNull Long chainId,
            @NotNull NetworkType networkType,
            String nativeSymbol,
            String explorerBaseurl) {
    }
}
