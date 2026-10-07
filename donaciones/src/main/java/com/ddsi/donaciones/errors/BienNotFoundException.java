package com.ddsi.donaciones.errors;

public class BienNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public BienNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public BienNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public BienNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public BienNotFoundException(Throwable cause) {
        super(cause);
    }}
