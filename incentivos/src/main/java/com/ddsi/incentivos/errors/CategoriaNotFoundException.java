package com.ddsi.incentivos.errors;

public class CategoriaNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public CategoriaNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public CategoriaNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public CategoriaNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public CategoriaNotFoundException(Throwable cause) {
        super(cause);
    }
}
