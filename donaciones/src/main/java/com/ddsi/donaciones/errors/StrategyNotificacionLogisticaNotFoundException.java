package com.ddsi.donaciones.errors;

public class StrategyNotificacionLogisticaNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public StrategyNotificacionLogisticaNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public StrategyNotificacionLogisticaNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public StrategyNotificacionLogisticaNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public StrategyNotificacionLogisticaNotFoundException(Throwable cause) {
        super(cause);
    }}
