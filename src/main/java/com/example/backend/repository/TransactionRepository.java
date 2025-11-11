package com.example.backend.repository;

import com.example.backend.models.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByNetworkId(Long networkId);

    List<Transaction> findByNetworkIdAndTxHash(Long networkId, String txHash);
}
