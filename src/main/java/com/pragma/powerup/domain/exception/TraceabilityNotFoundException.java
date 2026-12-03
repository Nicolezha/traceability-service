package com.pragma.powerup.domain.exception;

public class TraceabilityNotFoundException extends RuntimeException {
    public TraceabilityNotFoundException(String message) {
        super(message);
    }
}
