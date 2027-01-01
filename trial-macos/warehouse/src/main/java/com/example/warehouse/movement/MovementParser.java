package com.example.warehouse.movement;

import java.util.regex.Pattern;

import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Component
public class MovementParser {

    private static final Pattern SKU = Pattern.compile("[A-Z0-9-]{2,40}");
    private static final long MAX_QUANTITY = 1_000_000;

    private final JsonMapper json;

    public MovementParser(JsonMapper json) {
        this.json = json;
    }

    public Movement parse(String payload) {
        if (payload == null) {
            throw new InvalidMovementException("empty message");
        }
        JsonNode node;
        try {
            node = json.readTree(payload);
        } catch (JacksonException e) {
            throw new InvalidMovementException("not valid JSON", e);
        }
        String movementId = text(node, "movementId", 64);
        String sku = text(node, "sku", 40);
        if (!SKU.matcher(sku).matches()) {
            throw new InvalidMovementException("unexpected sku format: " + sku);
        }
        JsonNode quantity = node.get("quantity");
        if (quantity == null || !quantity.isIntegralNumber() || !quantity.canConvertToLong()) {
            throw new InvalidMovementException("quantity must be a whole number");
        }
        long value = quantity.longValue();
        if (value == 0 || Math.abs(value) > MAX_QUANTITY) {
            throw new InvalidMovementException("quantity out of range: " + value);
        }
        JsonNode device = node.get("deviceId");
        String deviceId = device != null && device.isString() ? device.stringValue() : null;
        if (deviceId != null && deviceId.length() > 40) {
            throw new InvalidMovementException("deviceId too long");
        }
        return new Movement(movementId, sku, value, deviceId);
    }

    private static String text(JsonNode node, String field, int maxLength) {
        JsonNode value = node.get(field);
        if (value == null || !value.isString() || value.stringValue().isBlank()) {
            throw new InvalidMovementException("missing field " + field);
        }
        if (value.stringValue().length() > maxLength) {
            throw new InvalidMovementException(field + " too long");
        }
        return value.stringValue();
    }
}
