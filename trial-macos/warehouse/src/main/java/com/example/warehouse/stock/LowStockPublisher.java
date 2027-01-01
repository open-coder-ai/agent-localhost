package com.example.warehouse.stock;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import com.example.warehouse.config.WarehouseProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class LowStockPublisher {

    private static final Logger log = LoggerFactory.getLogger(LowStockPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;
    private final String topic;

    public LowStockPublisher(KafkaTemplate<String, String> kafka, JsonMapper json,
                             WarehouseProperties properties) {
        this.kafka = kafka;
        this.json = json;
        this.topic = properties.lowStockTopic();
    }

    public void publish(StockChange change) {
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("type", "low-stock");
        event.put("sku", change.sku());
        event.put("quantity", change.after());
        event.put("reorderLevel", change.reorderLevel());
        event.put("at", Instant.now().toString());

        kafka.send(topic, change.sku(), json.writeValueAsString(event));
        log.info("low stock for {}: {} left", change.sku(), change.after());
    }
}
