package com.example.checkouts;

import java.time.Duration;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** The card company. It charges only once for the same Idempotency-Key. */
@Component
class Cards {

    record Payment(String paymentId, String status) {
    }

    private final RestClient cards;

    Cards(@Value("${checkouts.cards-url}") String url, @Value("${checkouts.cards-timeout}") Duration timeout) {
        cards = RemoteCall.client(url, timeout);
    }

    String charge(String orderId, long cents) {
        Payment payment = RemoteCall.ask("cards", () -> cards.post().uri("/payments")
                .header("Idempotency-Key", orderId)
                .body(Map.of("orderId", orderId, "cents", cents))
                .retrieve().body(Payment.class));
        if (payment == null || payment.paymentId() == null || !"PAID".equals(payment.status())) {
            throw new Unavailable("cards gives an answer that this service doesn't know", null);
        }
        return payment.paymentId();
    }

    /** Undoes whatever the card company has done, or still does, for this order. */
    void cancel(String orderId) {
        RemoteCall.ask("cards", () -> cards.post().uri("/payments/cancel").body(Map.of("orderId", orderId))
                .retrieve().toBodilessEntity());
    }

    void refund(String paymentId) {
        RemoteCall.ask("cards", () -> cards.post().uri("/payments/{id}/refund", paymentId)
                .retrieve().toBodilessEntity());
    }
}
