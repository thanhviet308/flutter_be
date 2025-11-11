package com.example.backend.models;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "prices", indexes = {
        @Index(name = "ux_price_asset_ccy", columnList = "asset_id, currency", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Price {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false, foreignKey = @ForeignKey(name = "fk_price_asset"))
    private Asset asset;

    @Column(length = 10, nullable = false)
    private String currency; // USD, VND

    @Column(precision = 38, scale = 18, nullable = false)
    private BigDecimal price;

    @Column(length = 60)
    private String source;

    @Column(name = "as_of")
    private OffsetDateTime asOf;
}
