package com.ddsi.donaciones.errors;

public class BienPerecederoNoTieneSubcategoriaPerecederaException extends RuntimeException {
    // Default no-argument constructor
    public BienPerecederoNoTieneSubcategoriaPerecederaException() {
        super();
    }

    // Constructor that accepts a custom error message
    public BienPerecederoNoTieneSubcategoriaPerecederaException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public BienPerecederoNoTieneSubcategoriaPerecederaException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public BienPerecederoNoTieneSubcategoriaPerecederaException(Throwable cause) {
        super(cause);
    }
}
