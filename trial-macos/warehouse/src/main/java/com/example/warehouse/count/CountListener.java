package com.example.warehouse.count;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import com.example.warehouse.config.WarehouseProperties;
import com.example.warehouse.movement.DeadLetterPublisher;
import com.example.warehouse.movement.InvalidMovementException;
import com.example.warehouse.stock.LowStockPublisher;
import com.example.warehouse.stock.StockChange;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class CountListener {

    private final CountService counts;
    private final LowStockPublisher lowStock;
    private final DeadLetterPublisher deadLetters;
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;
    private final String topic;

    public CountListener(CountService counts, LowStockPublisher lowStock, DeadLetterPublisher deadLetters,
                         KafkaTemplate<String, String> kafka, JsonMapper json,
                         @Value("${ADJUSTMENT_TOPIC:warehouse.adjustments}") String topic) {
        this.counts = counts;
        this.lowStock = lowStock;
        this.deadLetters = deadLetters;
        this.kafka = kafka;
        this.json = json;
        this.topic = topic;
    }

    @KafkaListener(topics = "${STOCKTAKE_TOPIC:warehouse.stocktakes}", properties = "auto.offset.reset=earliest")
    public void onCount(ConsumerRecord<String, String> record) throws Exception {
        String id;
        String sku;
        String by;
        String note;
        long counted;
        OffsetDateTime at;
        try {
            JsonNode node = json.readTree(record.value());
            id = node.get("countId").stringValue();
            sku = node.get("sku").stringValue();
            JsonNode number = node.get("counted");
            if (!number.isIntegralNumber() || number.longValue() < 0) {
                throw new InvalidMovementException("counted");
            }
            counted = number.longValue();
            at = OffsetDateTime.parse(node.get("countedAt").stringValue());
            by = node.has("countedBy") ? node.get("countedBy").stringValue() : "";
            note = node.has("note") ? node.get("note").stringValue() : "";
        } catch (RuntimeException e) {
            deadLetters.publish(record, String.valueOf(e.getMessage()));
            return;
        }
        CountService.Applied applied = counts.apply(id, sku, counted, at.toInstant(), by, note);
        CountService.Count count = applied.count();
        if (count.previous() == count.counted()) {
            return;
        }
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("type", "stock-adjusted");
        event.put("countId", count.countId());
        event.put("sku", sku);
        event.put("previous", count.previous());
        event.put("counted", count.counted());
        event.put("difference", count.counted() - count.previous());
        event.put("countedAt", count.countedAt().toString());
        kafka.send(topic, sku, json.writeValueAsString(event)).get();
        StockChange change = new StockChange(sku, count.previous(), count.counted(), applied.reorderLevel());
        if (change.droppedBelowReorderLevel()) {
            lowStock.publish(change);
        }
    }
}
