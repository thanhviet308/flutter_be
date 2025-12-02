package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.models.Address;
import com.example.backend.models.Transaction;
import com.example.backend.models.User;
import com.example.backend.repository.AddressRepository;
import com.example.backend.repository.TransactionRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransactionHistoryService {
    private final AddressRepository addresses;
    private final TransactionRepository txs;
    private final UserRepository users;

    public TransactionHistoryService(AddressRepository addresses, TransactionRepository txs, UserRepository users) {
        this.addresses = addresses;
        this.txs = txs;
        this.users = users;
    }

    public List<Transaction> listByUser(Long userId, String requesterEmail, Long networkId) {
        assertUserOwnership(userId, requesterEmail);
        List<Address> addrs = addresses.findByWalletUserId(userId);
        List<String> addrStrings = addrs.stream().map(Address::getAddress).collect(Collectors.toList());
        if (addrStrings.isEmpty()) return List.of();
        return txs.findUserTransactions(addrStrings, networkId);
    }

    private void assertUserOwnership(Long userId, String requesterEmail) {
        User user = users.findById(userId).orElseThrow(() -> new ResourceNotFound("User not found: " + userId));
        if (requesterEmail == null || !user.getEmail().equals(requesterEmail)) {
            throw new org.springframework.security.access.AccessDeniedException("Forbidden");
        }
    }
}