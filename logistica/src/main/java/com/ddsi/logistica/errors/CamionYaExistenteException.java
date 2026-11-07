package com.ddsi.logistica.errors;

public class CamionYaExistenteException extends RuntimeException {
    // Default no-argument constructor
    public CamionYaExistenteException() {
        super();
    }

    // Constructor that accepts a custom error message
    public CamionYaExistenteException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public CamionYaExistenteException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public CamionYaExistenteException(Throwable cause) {
        super(cause);
    }}
