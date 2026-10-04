package com.ddsi.logistica.errors;

public class RutaNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public RutaNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public RutaNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public RutaNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public RutaNotFoundException(Throwable cause) {
        super(cause);
    }
}
