package com.ddsi.logistica.errors;

public class EntregaNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public EntregaNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public EntregaNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public EntregaNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public EntregaNotFoundException(Throwable cause) {
        super(cause);
    }
}
