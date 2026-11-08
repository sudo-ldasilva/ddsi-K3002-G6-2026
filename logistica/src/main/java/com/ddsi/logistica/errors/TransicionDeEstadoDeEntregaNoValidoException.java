package com.ddsi.logistica.errors;

public class TransicionDeEstadoDeEntregaNoValidoException extends RuntimeException {
    // Default no-argument constructor
    public TransicionDeEstadoDeEntregaNoValidoException() {
        super();
    }

    // Constructor that accepts a custom error message
    public TransicionDeEstadoDeEntregaNoValidoException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public TransicionDeEstadoDeEntregaNoValidoException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public TransicionDeEstadoDeEntregaNoValidoException(Throwable cause) {
        super(cause);
    }
}
