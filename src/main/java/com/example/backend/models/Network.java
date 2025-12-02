package com.example.backend.models;

import com.example.backend.enums.NetworkType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "networks", indexes = {
        @Index(name = "ux_network_type_chain", columnList = "network_type, chain_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Network {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(name = "chain_id", nullable = false)
    private Long chainId;

    @Enumerated(EnumType.STRING)
    @Column(name = "network_type", nullable = false, length = 20)
    private NetworkType networkType;

    @Column(name = "native_symbol", length = 16)
    private String nativeSymbol;

    @Column(name = "explorer_baseurl", columnDefinition = "text")
    private String explorerBaseurl;

    @Column(name = "logo_url", columnDefinition = "text")
    private String logoUrl;
}
