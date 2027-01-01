package com.example.warehouse.count;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;

import com.example.warehouse.config.WarehouseProperties;
import com.example.warehouse.stock.Balance;
import com.example.warehouse.stock.StockRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CountService {

    public record Count(String countId, long previous, long counted, Instant countedAt,
                        String countedBy, String note) {
    }

    public record Applied(String sku, Count count, long reorderLevel) {
    }

    private final JdbcTemplate jdbc;
    private final StockRepository stock;
    private final long defaultLevel;

    public CountService(JdbcTemplate jdbc, StockRepository stock, WarehouseProperties properties) {
        this.jdbc = jdbc;
        this.stock = stock;
        this.defaultLevel = properties.defaultReorderLevel();
    }

    /** A repeated count returns what was stored, so that its events can be sent again. */
    @Transactional
    public Applied apply(String countId, String sku, long counted, Instant at, String by, String note) {
        var current = stock.find(sku);
        long level = current.map(Balance::reorderLevel).orElse(defaultLevel);
        var earlier = query("WHERE count_id = ?", countId);
        if (!earlier.isEmpty()) {
            return new Applied(sku, earlier.get(0), level);
        }
        long previous = current.map(Balance::quantity).orElse(0L);
        jdbc.update("INSERT INTO stock_count (count_id, sku, previous_quantity, counted_quantity, "
                        + "counted_at, counted_by, note) VALUES (?, ?, ?, ?, ?, ?, ?)",
                countId, sku, previous, counted, LocalDateTime.ofInstant(at, ZoneOffset.UTC), by, note);
        if (current.isPresent()) {
            stock.updateQuantity(sku, counted);
        } else {
            stock.insert(sku, counted, level);
        }
        return new Applied(sku, new Count(countId, previous, counted, at, by, note), level);
    }

    public List<Count> history(String sku) {
        return query("WHERE sku = ? ORDER BY counted_at DESC FETCH FIRST 10 ROWS ONLY", sku);
    }

    private List<Count> query(String where, String argument) {
        return jdbc.query("SELECT count_id, previous_quantity, counted_quantity, counted_at, "
                        + "counted_by, note FROM stock_count " + where,
                (rs, row) -> new Count(rs.getString(1), rs.getLong(2), rs.getLong(3),
                        rs.getObject(4, LocalDateTime.class).toInstant(ZoneOffset.UTC),
                        Objects.toString(rs.getString(5), ""), Objects.toString(rs.getString(6), "")),
                argument);
    }
}
