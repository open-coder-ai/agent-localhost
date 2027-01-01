package com.example.checkouts;

/** Another system, or this one, says no for good: asking again doesn't help. */
class Refused extends RuntimeException {

    private final int status;

    Refused(int status, String message) {
        super(message);
        this.status = status;
    }

    int status() {
        return status;
    }
}
