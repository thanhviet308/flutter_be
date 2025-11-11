package com.example.backend.models;

import com.example.backend.enums.AssetType;
import com.fasterxml.jackson.databind.JsonNode;
import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "assets", indexes = {
        @Index(name = "ux_asset_net_contract_native", columnList = "network_id, contract_addr, is_native", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Asset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "network_id", nullable = false, foreignKey = @ForeignKey(name = "fk_asset_network"))
    private Network network;

    @Enumerated(EnumType.STRING)
    @Column(name = "asset_type", nullable = false, length = 20)
    private AssetType assetType;

    @Column(name = "contract_addr", columnDefinition = "text")
    private String contractAddr; // null if native

    @Column(length = 40)
    private String symbol;

    @Column(length = 200)
    private String name;

    private Integer decimals;

    @Column(name = "token_standard", length = 20)
    private String tokenStandard; // ERC20/ERC721/...

    @Column(name = "is_native", nullable = false)
    @Builder.Default
    private Boolean isNative = false;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private JsonNode metadata;
}
