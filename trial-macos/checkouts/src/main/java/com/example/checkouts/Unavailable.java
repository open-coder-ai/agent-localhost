package com.example.checkouts;

/** Another system gives no usable answer. */
class Unavailable extends RuntimeException {

    Unavailable(String message, Throwable cause) {
        super(message, cause);
    }
}
