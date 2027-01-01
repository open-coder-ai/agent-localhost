package com.example.warehouse.stock;

import java.time.Instant;

public record Balance(String sku, long quantity, long reorderLevel, Instant updatedAt) {
}
