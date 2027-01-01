package com.example.checkouts;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderController {

    private static final Logger LOG = LoggerFactory.getLogger(OrderController.class);

    private final Checkout checkout;

    OrderController(Checkout checkout) {
        this.checkout = checkout;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    Checkout.Order take(@RequestBody Checkout.Request request) {
        if (blank(request.orderId()) || blank(request.item()) || blank(request.address()) || request.cents() < 1) {
            throw new Refused(400, "orderId, item, address and cents are needed");
        }
        return checkout.take(request);
    }

    @GetMapping("/orders/{id}")
    Checkout.Order order(@PathVariable String id) {
        return checkout.find(id).orElseThrow(() -> new Refused(404, "no order " + id));
    }

    /** Answers 200 as long as the service runs. */
    @GetMapping("/health")
    Map<String, String> health() {
        return Map.of("status", "UP");
    }

    private static boolean blank(String text) {
        return text == null || text.isBlank();
    }

    @ExceptionHandler
    ResponseEntity<Map<String, String>> refused(Refused e) {
        return ResponseEntity.status(e.status()).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler
    ResponseEntity<Map<String, String>> unavailable(Unavailable e) {
        LOG.warn("order not taken: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", e.getMessage()));
    }
}
