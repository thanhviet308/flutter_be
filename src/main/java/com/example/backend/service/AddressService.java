package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.models.Address;
import com.example.backend.models.Network;
import com.example.backend.models.Wallet;
import com.example.backend.repository.AddressRepository;
import com.example.backend.repository.NetworkRepository;
import com.example.backend.repository.WalletRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressService {
    private final AddressRepository addresses;
    private final WalletRepository wallets;
    private final NetworkRepository networks;

    public AddressService(AddressRepository addresses, WalletRepository wallets, NetworkRepository networks) {
        this.addresses = addresses;
        this.wallets = wallets;
        this.networks = networks;
    }

    public List<Address> listByWallet(Long walletId) {
        if (!wallets.existsById(walletId))
            throw new ResourceNotFound("Wallet not found: " + walletId);
        return addresses.findByWalletId(walletId);
    }

    public Address create(Long walletId, Address a, Long networkId) {
        Wallet wallet = wallets.findById(walletId)
                .orElseThrow(() -> new ResourceNotFound("Wallet not found: " + walletId));
        Network network = networks.findById(networkId)
                .orElseThrow(() -> new ResourceNotFound("Network not found: " + networkId));
        a.setWallet(wallet);
        a.setNetwork(network);
        return addresses.save(a);
    }
}
