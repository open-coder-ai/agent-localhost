package com.example.warehouse.web;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.example.warehouse.stock.Balance;
import com.example.warehouse.stock.StockRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BalanceController {

    private static final Logger log = LoggerFactory.getLogger(BalanceController.class);

    private final StockRepository repository;
    private final Map<String, Balance> lastSeen = new ConcurrentHashMap<>();

    public BalanceController(StockRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/stock/{sku}")
    public ResponseEntity<Balance> balance(@PathVariable String sku) {
        try {
            Optional<Balance> found = repository.find(sku);
            found.ifPresent(balance -> lastSeen.put(sku, balance));
            return ResponseEntity.of(found);
        } catch (DataAccessException e) {
            // Keep the shop-floor screens working through short database hiccups.
            Balance remembered = lastSeen.get(sku);
            if (remembered != null) {
                log.debug("database unavailable, serving remembered balance of {}", sku, e);
                return ResponseEntity.ok(remembered);
            }
            log.error("cannot read balance of {}", sku, e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }
}
