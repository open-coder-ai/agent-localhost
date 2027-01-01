package com.example.warehouse.movement;

/** The message can never be applied, however often it is read. */
public class InvalidMovementException extends RuntimeException {

    public InvalidMovementException(String message) {
        super(message);
    }

    public InvalidMovementException(String message, Throwable cause) {
        super(message, cause);
    }
}
