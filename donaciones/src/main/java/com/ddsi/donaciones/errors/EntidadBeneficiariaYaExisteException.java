package com.ddsi.donaciones.errors;

public class EntidadBeneficiariaYaExisteException extends RuntimeException {
    // Default no-argument constructor
    public EntidadBeneficiariaYaExisteException() {
        super();
    }

    // Constructor that accepts a custom error message
    public EntidadBeneficiariaYaExisteException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public EntidadBeneficiariaYaExisteException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public EntidadBeneficiariaYaExisteException(Throwable cause) {
        super(cause);
    }
}
