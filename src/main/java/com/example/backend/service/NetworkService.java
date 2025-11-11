package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.models.Network;
import com.example.backend.repository.NetworkRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NetworkService {
    private final NetworkRepository networks;

    public NetworkService(NetworkRepository networks) {
        this.networks = networks;
    }

    public List<Network> list() {
        return networks.findAll();
    }

    public Network get(Long id) {
        return networks.findById(id).orElseThrow(() -> new ResourceNotFound("Network not found: " + id));
    }

    public Network create(Network n) {
        return networks.save(n);
    }
}
