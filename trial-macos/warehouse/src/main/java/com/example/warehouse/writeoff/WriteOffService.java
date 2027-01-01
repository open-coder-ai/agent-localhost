package com.example.warehouse.writeoff;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.warehouse.config.WarehouseProperties;
import com.example.warehouse.stock.Balance;
import com.example.warehouse.stock.StockRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;

/** Damaged or lost goods: the balance goes down, and accounting is told. */
@Service
public class WriteOffService {

    public record Result(boolean fresh, long left) {
    }

    private final JdbcTemplate jdbc;
    private final StockRepository stock;
    private final TransactionTemplate transaction;
    private final Accounting accounting;
    private final JsonMapper json;
    private final long defaultLevel;

    public WriteOffService(JdbcTemplate jdbc, StockRepository stock, TransactionTemplate transaction,
                           Accounting accounting, JsonMapper json, WarehouseProperties properties) {
        this.jdbc = jdbc;
        this.stock = stock;
        this.transaction = transaction;
        this.accounting = accounting;
        this.json = json;
        this.defaultLevel = properties.defaultReorderLevel();
    }

    public Result writeOff(String sku, String id, long quantity, String reason) {
        String[] event = new String[1];
        Result result = transaction.execute(status -> {
            List<Long> earlier = jdbc.queryForList(
                    "SELECT quantity_left FROM write_off WHERE write_off_id = ?", Long.class, id);
            if (!earlier.isEmpty()) {
                return new Result(false, earlier.get(0));
            }
            var current = stock.find(sku);
            long left = current.map(Balance::quantity).orElse(0L) - quantity;
            jdbc.update("INSERT INTO write_off (write_off_id, sku, quantity, quantity_left, reason) "
                    + "VALUES (?, ?, ?, ?, ?)", id, sku, quantity, left, reason);
            if (current.isPresent()) {
                stock.updateQuantity(sku, left);
            } else {
                stock.insert(sku, left, defaultLevel);
            }
            event[0] = event(sku, id, quantity, reason);
            accounting.tell(id, sku, event[0]);
            return new Result(true, left);
        });
        return result;
    }

    private String event(String sku, String id, long quantity, String reason) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("type", "written-off");
        event.put("writeOffId", id);
        event.put("sku", sku);
        event.put("quantity", quantity);
        event.put("reason", reason);
        event.put("at", Instant.now().toString());
        return json.writeValueAsString(event);
    }
}
