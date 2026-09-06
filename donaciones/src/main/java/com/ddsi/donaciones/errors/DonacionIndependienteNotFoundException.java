package com.ddsi.donaciones.errors;

public class DonacionIndependienteNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public DonacionIndependienteNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public DonacionIndependienteNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public DonacionIndependienteNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public DonacionIndependienteNotFoundException(Throwable cause) {
        super(cause);
    }
}
