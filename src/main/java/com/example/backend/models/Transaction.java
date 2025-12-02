package com.example.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.example.backend.enums.TxStatus;
import com.fasterxml.jackson.databind.JsonNode;
import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "ux_tx_net_hash", columnList = "network_id, tx_hash", unique = true),
        @Index(name = "ix_tx_net_time", columnList = "network_id, block_time")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "network_id", nullable = false, foreignKey = @ForeignKey(name = "fk_tx_network"))
    @JsonIgnore
    private Network network;

    @Column(name = "tx_hash", columnDefinition = "text", nullable = false)
    private String txHash;

    @Column(name = "block_number")
    private Long blockNumber;

    @Column(name = "block_time")
    private OffsetDateTime blockTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private TxStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fee_asset_id", foreignKey = @ForeignKey(name = "fk_tx_fee_asset"))
    @JsonIgnore
    private Asset feeAsset;

    @Column(name = "fee_amount", precision = 78, scale = 0)
    private BigDecimal feeAmount;

    @Type(JsonType.class)
    @Column(name = "raw", columnDefinition = "jsonb")
    private JsonNode raw;
}
