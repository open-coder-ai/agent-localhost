package com.example.checkouts;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Takes an order: first the money, then the shipment. */
@Service
class Checkout {

    record Request(String orderId, String item, long cents, String address) {
    }

    record Order(String orderId, String item, long cents, String address, String paymentId, String shipmentId) {
    }

    private static final Logger LOG = LoggerFactory.getLogger(Checkout.class);

    private final Cards cards;
    private final Shipping shipping;
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, Object> locks = new ConcurrentHashMap<>();
    private volatile String paid;

    Checkout(Cards cards, Shipping shipping) {
        this.cards = cards;
        this.shipping = shipping;
    }

    Optional<Order> find(String orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }

    Order take(Request request) {
        synchronized (locks.computeIfAbsent(request.orderId(), id -> new Object())) {
            Order known = orders.get(request.orderId());
            if (known != null) {
                return known;
            }
            String paymentId;
            try {
                paymentId = cards.charge(request.orderId(), request.cents());
            } catch (Unavailable e) {
                LOG.warn("order {}: no answer about the payment, it is cancelled", request.orderId());
                cards.cancel(request.orderId());
                throw e;
            }
            String shipmentId;
            try {
                shipmentId = shipping.book(request.orderId(), request.item(), request.address());
            } catch (Refused | Unavailable e) {
                LOG.warn("order {} can't be shipped, payment {} goes back", request.orderId(), paymentId);
                cards.refund(paid == null ? paymentId : paid);
                throw e;
            }
            Order order = new Order(request.orderId(), request.item(), request.cents(), request.address(),
                    paymentId, shipmentId);
            orders.put(order.orderId(), order);
            paid = paymentId;
            return order;
        }
    }
}
