package com.example.backend.models;

import com.example.backend.enums.TxType;
import com.fasterxml.jackson.databind.JsonNode;
import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;

@Entity
@Table(name = "tx_actions", indexes = {
        @Index(name = "ix_txaction_type", columnList = "action_type")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TxAction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tx_id", nullable = false, foreignKey = @ForeignKey(name = "fk_txaction_tx"))
    private Transaction transaction;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", length = 20, nullable = false)
    private TxType actionType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", foreignKey = @ForeignKey(name = "fk_txaction_asset"))
    private Asset asset; // nullable for native

    @Column(name = "amount", precision = 78, scale = 0)
    private BigDecimal amount;

    @Column(name = "from_address", columnDefinition = "text")
    private String fromAddress;

    @Column(name = "to_address", columnDefinition = "text")
    private String toAddress;

    @Type(JsonType.class)
    @Column(name = "decoded", columnDefinition = "jsonb")
    private JsonNode decoded;
}
