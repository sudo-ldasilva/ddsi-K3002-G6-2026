package com.ddsi.notificaciones.errors;

public class NoMasContactosException extends RuntimeException {
    // Default no-argument constructor
    public NoMasContactosException() {
        super();
    }

    // Constructor that accepts a custom error message
    public NoMasContactosException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public NoMasContactosException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public NoMasContactosException(Throwable cause) {
        super(cause);
    }
}
