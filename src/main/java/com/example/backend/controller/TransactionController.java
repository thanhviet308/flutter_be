package com.example.backend.controller;

import com.example.backend.enums.TxStatus;
import com.example.backend.enums.TxType;
import com.example.backend.models.*;
import com.example.backend.service.TransactionService;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TransactionController {
    private final TransactionService txService;

    public TransactionController(TransactionService txService) {
        this.txService = txService;
    }

    @GetMapping("/networks/{networkId}/transactions")
    public List<Transaction> listByNetwork(@PathVariable Long networkId, @RequestParam(required = false) String hash) {
        return txService.list(networkId, hash);
    }

    @PostMapping("/networks/{networkId}/transactions")
    public ResponseEntity<Transaction> create(@PathVariable Long networkId, @RequestBody CreateTx req) {
        Transaction t = Transaction.builder()
                .txHash(req.txHash())
                .blockNumber(req.blockNumber())
                .blockTime(req.blockTime())
                .status(req.status())
                .feeAsset(req.feeAssetId() == null ? null : Asset.builder().id(req.feeAssetId()).build())
                .feeAmount(req.feeAmount())
                .raw(req.raw())
                .build();
        Transaction saved = txService.create(networkId, t);
        return ResponseEntity.created(URI.create("/api/transactions/" + saved.getId())).body(saved);
    }

    @GetMapping("/transactions/{txId}/actions")
    public List<TxAction> listActions(@PathVariable Long txId) {
        return txService.listActions(txId);
    }

    @PostMapping("/transactions/{txId}/actions")
    public ResponseEntity<TxAction> createAction(@PathVariable Long txId, @RequestBody CreateAction req) {
        TxAction a = TxAction.builder()
                .actionType(req.actionType())
                .asset(req.assetId() == null ? null : Asset.builder().id(req.assetId()).build())
                .amount(req.amount())
                .fromAddress(req.fromAddress())
                .toAddress(req.toAddress())
                .decoded(req.decoded())
                .build();
        TxAction saved = txService.createAction(txId, a);
        return ResponseEntity.created(URI.create("/api/tx-actions/" + saved.getId())).body(saved);
    }

    public record CreateTx(@NotNull String txHash, Long blockNumber, OffsetDateTime blockTime, TxStatus status,
            Long feeAssetId, BigDecimal feeAmount, JsonNode raw) {
    }

    public record CreateAction(@NotNull TxType actionType, Long assetId, BigDecimal amount,
            String fromAddress, String toAddress, JsonNode decoded) {
    }
}
