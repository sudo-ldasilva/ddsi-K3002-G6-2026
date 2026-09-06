package com.ddsi.donaciones.errors;

public class EntidadBeneficiariaNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public EntidadBeneficiariaNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public EntidadBeneficiariaNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public EntidadBeneficiariaNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public EntidadBeneficiariaNotFoundException(Throwable cause) {
        super(cause);
    }
}
