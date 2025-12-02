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

    public List<Address> listByWallet(Long walletId, String requesterEmail) {
        Wallet wallet = wallets.findById(walletId)
                .orElseThrow(() -> new ResourceNotFound("Wallet not found: " + walletId));
        assertWalletOwnership(wallet, requesterEmail);
        return addresses.findByWalletId(walletId);
    }

    public Address create(Long walletId, Address a, Long networkId, String requesterEmail) {
        Wallet wallet = wallets.findById(walletId)
                .orElseThrow(() -> new ResourceNotFound("Wallet not found: " + walletId));
        assertWalletOwnership(wallet, requesterEmail);
        Network network = networks.findById(networkId)
                .orElseThrow(() -> new ResourceNotFound("Network not found: " + networkId));
        a.setWallet(wallet);
        a.setNetwork(network);
        return addresses.save(a);
    }

    public Address updateLabel(Long addressId, String requesterEmail, String label) {
        Address addr = addresses.findById(addressId)
                .orElseThrow(() -> new ResourceNotFound("Address not found: " + addressId));
        assertWalletOwnership(addr.getWallet(), requesterEmail);
        addr.setLabel(label);
        return addresses.save(addr);
    }

    public void delete(Long addressId, String requesterEmail) {
        Address addr = addresses.findById(addressId)
                .orElseThrow(() -> new ResourceNotFound("Address not found: " + addressId));
        assertWalletOwnership(addr.getWallet(), requesterEmail);
        addresses.delete(addr);
    }

    private void assertWalletOwnership(Wallet wallet, String requesterEmail) {
        if (requesterEmail == null || wallet.getUser() == null || !wallet.getUser().getEmail().equals(requesterEmail)) {
            throw new org.springframework.security.access.AccessDeniedException("Forbidden");
        }
    }
}
