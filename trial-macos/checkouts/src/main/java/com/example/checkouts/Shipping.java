package com.example.checkouts;

import java.time.Duration;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** The parcel company. It books one shipment for each order number. */
@Component
class Shipping {

    record Shipment(String shipmentId) {
    }

    private final RestClient shipping;

    Shipping(@Value("${checkouts.shipping-url}") String url, @Value("${checkouts.shipping-timeout}") Duration timeout) {
        shipping = RemoteCall.client(url, timeout);
    }

    String book(String orderId, String item, String address) {
        Shipment shipment = RemoteCall.ask("shipping", () -> shipping.post().uri("/shipments")
                .body(Map.of("orderId", orderId, "item", item, "address", address))
                .retrieve().body(Shipment.class));
        if (shipment == null || shipment.shipmentId() == null) {
            throw new Unavailable("shipping gives an answer that this service doesn't know", null);
        }
        return shipment.shipmentId();
    }
}
