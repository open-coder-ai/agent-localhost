package com.example.warehouse.movement;

import com.example.warehouse.stock.LowStockPublisher;
import com.example.warehouse.stock.StockChange;
import com.example.warehouse.stock.StockService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class MovementListener {

    private static final Logger log = LoggerFactory.getLogger(MovementListener.class);

    private final MovementParser parser;
    private final StockService stock;
    private final LowStockPublisher lowStock;
    private final DeadLetterPublisher deadLetters;

    public MovementListener(MovementParser parser, StockService stock,
                            LowStockPublisher lowStock, DeadLetterPublisher deadLetters) {
        this.parser = parser;
        this.stock = stock;
        this.lowStock = lowStock;
        this.deadLetters = deadLetters;
    }

    @KafkaListener(topics = "${warehouse.movements-topic}")
    public void onMovement(ConsumerRecord<String, String> record) {
        Movement movement;
        try {
            movement = parser.parse(record.value());
        } catch (InvalidMovementException e) {
            log.warn("rejecting message {}-{}@{}: {}",
                    record.topic(), record.partition(), record.offset(), e.getMessage());
            deadLetters.publish(record, e.getMessage());
            return;
        }

        // apply() has committed by the time it returns; only then do we tell others.
        stock.apply(movement)
                .filter(StockChange::droppedBelowReorderLevel)
                .ifPresent(lowStock::publish);
    }
}
