package com.ddsi.donaciones.errors;

public class DireccionNoUbicadaException extends RuntimeException {
    // Default no-argument constructor
    public DireccionNoUbicadaException() {
        super();
    }

    // Constructor that accepts a custom error message
    public DireccionNoUbicadaException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public DireccionNoUbicadaException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public DireccionNoUbicadaException(Throwable cause) {
        super(cause);
    }
}
