package com.example.warehouse.movement;

/** One stock movement: positive quantity is goods in, negative is goods out. */
public record Movement(String movementId, String sku, long quantity, String deviceId) {
}
