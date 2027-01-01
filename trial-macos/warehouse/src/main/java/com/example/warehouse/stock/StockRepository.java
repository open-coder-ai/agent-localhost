package com.example.warehouse.stock;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

import com.example.warehouse.movement.Movement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class StockRepository {

    private final JdbcTemplate jdbc;

    public StockRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Fails with DuplicateKeyException when the movement was applied before. */
    public void recordMovement(Movement movement) {
        jdbc.update("INSERT INTO processed_movement "
                        + "(movement_id, sku, quantity, device_id, processed_at) "
                        + "VALUES (?, ?, ?, ?, ?)",
                movement.movementId(), movement.sku(), movement.quantity(),
                movement.deviceId(), Timestamp.from(Instant.now()));
    }

    public Optional<Balance> find(String sku) {
        return jdbc.query("SELECT sku, quantity, reorder_level, updated_at "
                        + "FROM stock_balance WHERE sku = ?",
                (rs, row) -> new Balance(
                        rs.getString("sku"),
                        rs.getLong("quantity"),
                        rs.getLong("reorder_level"),
                        rs.getTimestamp("updated_at").toInstant()),
                sku).stream().findFirst();
    }

    public void insert(String sku, long quantity, long reorderLevel) {
        jdbc.update("INSERT INTO stock_balance (sku, quantity, reorder_level, updated_at) "
                        + "VALUES (?, ?, ?, ?)",
                sku, quantity, reorderLevel, Timestamp.from(Instant.now()));
    }

    public void updateQuantity(String sku, long quantity) {
        jdbc.update("UPDATE stock_balance SET quantity = ?, updated_at = ? WHERE sku = ?",
                quantity, Timestamp.from(Instant.now()), sku);
    }
}
