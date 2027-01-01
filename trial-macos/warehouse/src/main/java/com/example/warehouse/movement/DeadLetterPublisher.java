package com.example.warehouse.movement;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.example.warehouse.config.WarehouseProperties;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeadLetterPublisher {

    private final KafkaTemplate<String, String> kafka;
    private final String topic;

    public DeadLetterPublisher(KafkaTemplate<String, String> kafka, WarehouseProperties properties) {
        this.kafka = kafka;
        this.topic = properties.deadLetterTopic();
    }

    /** Returns only once the broker has the message, so the original may then be committed. */
    public void publish(ConsumerRecord<String, String> original, String reason) {
        ProducerRecord<String, String> record =
                new ProducerRecord<>(topic, original.key(), original.value());
        record.headers().add("x-reason", reason.getBytes(StandardCharsets.UTF_8));
        record.headers().add("x-source",
                (original.topic() + "-" + original.partition() + "@" + original.offset())
                        .getBytes(StandardCharsets.UTF_8));
        try {
            kafka.send(record).get(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while writing to " + topic, e);
        } catch (ExecutionException | TimeoutException e) {
            throw new IllegalStateException("could not write to " + topic, e);
        }
    }
}
