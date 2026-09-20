package com.ddsi.donaciones.errors;

public class DonanteYaExistenteException extends RuntimeException {
    // Default no-argument constructor
    public DonanteYaExistenteException() {
        super();
    }

    // Constructor that accepts a custom error message
    public DonanteYaExistenteException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public DonanteYaExistenteException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public DonanteYaExistenteException(Throwable cause) {
        super(cause);
    }
}
