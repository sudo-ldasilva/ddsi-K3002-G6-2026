package com.ddsi.donaciones.errors;

public class BienYaExistenteException extends RuntimeException {
    // Default no-argument constructor
    public BienYaExistenteException() {
        super();
    }

    // Constructor that accepts a custom error message
    public BienYaExistenteException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public BienYaExistenteException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public BienYaExistenteException(Throwable cause) {
        super(cause);
    }
}
