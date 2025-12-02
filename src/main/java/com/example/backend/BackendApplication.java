package com.example.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

/**
 * Backend chỉ làm proxy cho blockchain APIs (Moralis, Helius, CoinGecko)
 * Không cần database vì Flutter app đang dùng Firestore để lưu wallets/addresses
 * Không cần Security vì blockchain endpoints là public APIs
 */
@SpringBootApplication(exclude = {
    DataSourceAutoConfiguration.class,
    HibernateJpaAutoConfiguration.class,
    SecurityAutoConfiguration.class
})
@ComponentScan(
    basePackages = "com.example.backend",
    includeFilters = {
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {
            com.example.backend.controller.BlockchainController.class,
            com.example.backend.integration.MoralisClient.class,
            com.example.backend.integration.HeliusClient.class,
            com.example.backend.integration.CoinGeckoClient.class
        })
    },
    useDefaultFilters = false
)
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

}
