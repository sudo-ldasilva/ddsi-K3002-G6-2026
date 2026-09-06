package com.ddsi.donaciones.errors;

public class NecesidadNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public NecesidadNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public NecesidadNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public NecesidadNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public NecesidadNotFoundException(Throwable cause) {
        super(cause);
    }
}
