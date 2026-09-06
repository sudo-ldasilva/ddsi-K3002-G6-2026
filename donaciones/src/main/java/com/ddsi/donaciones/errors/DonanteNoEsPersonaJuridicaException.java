package com.ddsi.donaciones.errors;

public class DonanteNoEsPersonaJuridicaException extends RuntimeException {
    // Default no-argument constructor
    public DonanteNoEsPersonaJuridicaException() {
        super();
    }

    // Constructor that accepts a custom error message
    public DonanteNoEsPersonaJuridicaException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public DonanteNoEsPersonaJuridicaException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public DonanteNoEsPersonaJuridicaException(Throwable cause) {
        super(cause);
    }
}
