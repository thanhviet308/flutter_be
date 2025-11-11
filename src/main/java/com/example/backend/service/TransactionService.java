package com.example.backend.service;

import com.example.backend.controller.ResourceNotFound;
import com.example.backend.models.Asset;
import com.example.backend.models.Transaction;
import com.example.backend.models.TxAction;
import com.example.backend.repository.AssetRepository;
import com.example.backend.repository.NetworkRepository;
import com.example.backend.repository.TransactionRepository;
import com.example.backend.repository.TxActionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {
    private final TransactionRepository txs;
    private final NetworkRepository networks;
    private final AssetRepository assets;
    private final TxActionRepository actions;

    public TransactionService(TransactionRepository txs, NetworkRepository networks, AssetRepository assets,
            TxActionRepository actions) {
        this.txs = txs;
        this.networks = networks;
        this.assets = assets;
        this.actions = actions;
    }

    public List<Transaction> list(Long networkId, String hash) {
        if (!networks.existsById(networkId))
            throw new ResourceNotFound("Network not found: " + networkId);
        if (hash == null)
            return txs.findByNetworkId(networkId);
        return txs.findByNetworkIdAndTxHash(networkId, hash);
    }

    public Transaction create(Long networkId, Transaction t) {
        var network = networks.findById(networkId)
                .orElseThrow(() -> new ResourceNotFound("Network not found: " + networkId));
        t.setNetwork(network);
        if (t.getFeeAsset() != null && t.getFeeAsset().getId() != null) {
            Long feeAssetId = t.getFeeAsset().getId();
            Asset feeAsset = assets.findById(feeAssetId)
                    .orElseThrow(() -> new ResourceNotFound("Asset not found: " + feeAssetId));
            t.setFeeAsset(feeAsset);
        }
        return txs.save(t);
    }

    public List<TxAction> listActions(Long txId) {
        if (!txs.existsById(txId))
            throw new ResourceNotFound("Transaction not found: " + txId);
        return actions.findByTransactionId(txId);
    }

    public TxAction createAction(Long txId, TxAction a) {
        Transaction tx = txs.findById(txId).orElseThrow(() -> new ResourceNotFound("Transaction not found: " + txId));
        a.setTransaction(tx);
        if (a.getAsset() != null) {
            Long assetId = a.getAsset().getId();
            Asset asset = assets.findById(assetId)
                    .orElseThrow(() -> new ResourceNotFound("Asset not found: " + assetId));
            a.setAsset(asset);
        }
        return actions.save(a);
    }
}
