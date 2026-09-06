package com.ddsi.donaciones.errors;

public class NecesidadYaCubiertaException extends RuntimeException {
    // Default no-argument constructor
    public NecesidadYaCubiertaException() {
        super();
    }

    // Constructor that accepts a custom error message
    public NecesidadYaCubiertaException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public NecesidadYaCubiertaException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public NecesidadYaCubiertaException(Throwable cause) {
        super(cause);
    }
}
