package com.ddsi.incentivos.errors;

public class MisionNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public MisionNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public MisionNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public MisionNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public MisionNotFoundException(Throwable cause) {
        super(cause);
    }
}
