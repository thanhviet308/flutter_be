package com.example.backend.repository;

import com.example.backend.models.Address;
import com.example.backend.models.Network;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {
    Optional<Address> findByNetworkAndAddress(Network network, String address);

    List<Address> findByWalletId(Long walletId);

    List<Address> findByWalletUserId(Long userId);
}
