package com.ddsi.logistica.errors;

public class JustificacionDeEntregaFallidaVaciaException extends RuntimeException {
    // Default no-argument constructor
    public JustificacionDeEntregaFallidaVaciaException() {
        super();
    }

    // Constructor that accepts a custom error message
    public JustificacionDeEntregaFallidaVaciaException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public JustificacionDeEntregaFallidaVaciaException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public JustificacionDeEntregaFallidaVaciaException(Throwable cause) {
        super(cause);
    }
}
