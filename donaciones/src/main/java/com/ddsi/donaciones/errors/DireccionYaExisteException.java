package com.ddsi.donaciones.errors;

public class DireccionYaExisteException extends RuntimeException {
    // Default no-argument constructor
    public DireccionYaExisteException() {
        super();
    }

    // Constructor that accepts a custom error message
    public DireccionYaExisteException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public DireccionYaExisteException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public DireccionYaExisteException(Throwable cause) {
        super(cause);
    }}
