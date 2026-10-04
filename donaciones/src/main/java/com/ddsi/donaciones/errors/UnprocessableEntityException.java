package com.ddsi.donaciones.errors;

public class UnprocessableEntityException extends RuntimeException {
    // Default no-argument constructor
    public UnprocessableEntityException() {
        super();
    }

    // Constructor that accepts a custom error message
    public UnprocessableEntityException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public UnprocessableEntityException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public UnprocessableEntityException(Throwable cause) {
        super(cause);
    }
}
