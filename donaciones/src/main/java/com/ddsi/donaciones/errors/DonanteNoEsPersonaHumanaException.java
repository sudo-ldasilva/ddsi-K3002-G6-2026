package com.ddsi.donaciones.errors;

public class DonanteNoEsPersonaHumanaException extends RuntimeException {
    // Default no-argument constructor
    public DonanteNoEsPersonaHumanaException() {
        super();
    }

    // Constructor that accepts a custom error message
    public DonanteNoEsPersonaHumanaException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public DonanteNoEsPersonaHumanaException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public DonanteNoEsPersonaHumanaException(Throwable cause) {
        super(cause);
    }
}
