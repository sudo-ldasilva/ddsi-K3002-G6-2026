package com.ddsi.donaciones.errors;

public class SubcategoriaNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public SubcategoriaNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public SubcategoriaNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public SubcategoriaNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public SubcategoriaNotFoundException(Throwable cause) {
        super(cause);
    }
}
