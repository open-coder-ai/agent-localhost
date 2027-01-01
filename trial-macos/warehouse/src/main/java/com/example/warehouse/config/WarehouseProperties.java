package com.example.warehouse.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "warehouse")
public record WarehouseProperties(
        String movementsTopic,
        String lowStockTopic,
        String deadLetterTopic,
        long defaultReorderLevel) {
}
