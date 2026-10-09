package com.ddsi.donaciones.errors;

public class DireccionNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public DireccionNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public DireccionNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public DireccionNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public DireccionNotFoundException(Throwable cause) {
        super(cause);
    }
}
