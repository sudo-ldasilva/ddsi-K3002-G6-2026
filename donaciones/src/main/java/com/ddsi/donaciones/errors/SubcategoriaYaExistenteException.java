package com.ddsi.donaciones.errors;

public class SubcategoriaYaExistenteException extends RuntimeException {
    // Default no-argument constructor
    public SubcategoriaYaExistenteException() {
        super();
    }

    // Constructor that accepts a custom error message
    public SubcategoriaYaExistenteException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public SubcategoriaYaExistenteException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public SubcategoriaYaExistenteException(Throwable cause) {
        super(cause);
    }
}
