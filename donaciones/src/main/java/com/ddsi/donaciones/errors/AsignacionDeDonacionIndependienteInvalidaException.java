package com.ddsi.donaciones.errors;

public class AsignacionDeDonacionIndependienteInvalidaException extends RuntimeException {
    // Default no-argument constructor
    public AsignacionDeDonacionIndependienteInvalidaException() {
        super();
    }

    // Constructor that accepts a custom error message
    public AsignacionDeDonacionIndependienteInvalidaException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public AsignacionDeDonacionIndependienteInvalidaException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public AsignacionDeDonacionIndependienteInvalidaException(Throwable cause) {
        super(cause);
    }}
