package com.example.warehouse.stock;

import java.util.Optional;

import com.example.warehouse.config.WarehouseProperties;
import com.example.warehouse.movement.Movement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private static final Logger log = LoggerFactory.getLogger(StockService.class);

    private final StockRepository repository;
    private final long defaultReorderLevel;

    public StockService(StockRepository repository, WarehouseProperties properties) {
        this.repository = repository;
        this.defaultReorderLevel = properties.defaultReorderLevel();
    }

    /**
     * Books a movement. The movement row and the new balance are committed together,
     * so a message that is delivered again changes nothing.
     */
    @Transactional
    public Optional<StockChange> apply(Movement movement) {
        try {
            repository.recordMovement(movement);
        } catch (DuplicateKeyException e) {
            log.info("movement {} already applied, skipping", movement.movementId());
            return Optional.empty();
        }

        Optional<Balance> current = repository.find(movement.sku());
        long before = current.map(Balance::quantity).orElse(0L);
        long level = current.map(Balance::reorderLevel).orElse(defaultReorderLevel);
        long after = before + movement.quantity();

        if (current.isPresent()) {
            repository.updateQuantity(movement.sku(), after);
        } else {
            repository.insert(movement.sku(), after, level);
        }
        if (after < 0) {
            log.warn("balance of {} is negative ({}) after movement {}",
                    movement.sku(), after, movement.movementId());
        }
        return Optional.of(new StockChange(movement.sku(), before, after, level));
    }
}
