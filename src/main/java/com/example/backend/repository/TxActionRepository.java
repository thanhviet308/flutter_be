package com.example.backend.repository;

import com.example.backend.models.TxAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TxActionRepository extends JpaRepository<TxAction, Long> {
    List<TxAction> findByTransactionId(Long transactionId);
}
