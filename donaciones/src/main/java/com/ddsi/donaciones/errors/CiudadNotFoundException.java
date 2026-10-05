package com.ddsi.donaciones.errors;

public class CiudadNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public CiudadNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public CiudadNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public CiudadNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public CiudadNotFoundException(Throwable cause) {
        super(cause);
    }}
