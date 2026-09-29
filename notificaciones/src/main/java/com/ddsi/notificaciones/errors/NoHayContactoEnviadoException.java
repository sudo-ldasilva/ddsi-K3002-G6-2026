package com.ddsi.notificaciones.errors;

public class NoHayContactoEnviadoException extends RuntimeException {
    // Default no-argument constructor
    public NoHayContactoEnviadoException() {
        super();
    }

    // Constructor that accepts a custom error message
    public NoHayContactoEnviadoException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public NoHayContactoEnviadoException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public NoHayContactoEnviadoException(Throwable cause) {
        super(cause);
    }
}
