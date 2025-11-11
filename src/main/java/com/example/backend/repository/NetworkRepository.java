package com.example.backend.repository;

import com.example.backend.enums.NetworkType;
import com.example.backend.models.Network;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NetworkRepository extends JpaRepository<Network, Long> {
    Optional<Network> findByNetworkTypeAndChainId(NetworkType type, Long chainId);
}
