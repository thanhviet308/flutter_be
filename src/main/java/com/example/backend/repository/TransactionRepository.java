package com.example.backend.repository;

import com.example.backend.models.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByNetworkId(Long networkId);

    List<Transaction> findByNetworkIdAndTxHash(Long networkId, String txHash);

    @Query("select distinct t from Transaction t join TxAction a on a.transaction.id = t.id where (a.fromAddress in :addresses or a.toAddress in :addresses) and (:networkId is null or t.network.id = :networkId)")
    List<Transaction> findUserTransactions(@Param("addresses") List<String> addresses, @Param("networkId") Long networkId);
}
