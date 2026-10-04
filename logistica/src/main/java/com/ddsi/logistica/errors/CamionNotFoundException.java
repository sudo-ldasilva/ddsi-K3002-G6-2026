package com.ddsi.logistica.errors;

public class CamionNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public CamionNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public CamionNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public CamionNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public CamionNotFoundException(Throwable cause) {
        super(cause);
    }
}
