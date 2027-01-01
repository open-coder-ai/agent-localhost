package com.example.warehouse.writeoff;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Events for accounting. */
@Component
public class Accounting {

    private final KafkaTemplate<String, String> kafka;
    private final String topic;

    public Accounting(KafkaTemplate<String, String> kafka,
                      @Value("${ADJUSTMENT_TOPIC:warehouse.adjustments}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    /** Part of the caller's transaction: without the event there is no write-off. */
    void tell(String id, String sku, String event) {
        try {
            kafka.send(topic, sku, event).get(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while telling accounting about " + id, e);
        } catch (Exception e) {
            throw new IllegalStateException("could not tell accounting about " + id, e);
        }
    }
}
