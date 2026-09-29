package com.ddsi.notificaciones.errors;

public class NotificacionStrategyNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public NotificacionStrategyNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public NotificacionStrategyNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public NotificacionStrategyNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public NotificacionStrategyNotFoundException(Throwable cause) {
        super(cause);
    }
}
