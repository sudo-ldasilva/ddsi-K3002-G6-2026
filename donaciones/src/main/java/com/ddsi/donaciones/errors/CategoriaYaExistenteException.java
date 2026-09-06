package com.ddsi.donaciones.errors;

public class CategoriaYaExistenteException extends RuntimeException {
    // Default no-argument constructor
    public CategoriaYaExistenteException() {
        super();
    }

    // Constructor that accepts a custom error message
    public CategoriaYaExistenteException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public CategoriaYaExistenteException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public CategoriaYaExistenteException(Throwable cause) {
        super(cause);
    }
}
