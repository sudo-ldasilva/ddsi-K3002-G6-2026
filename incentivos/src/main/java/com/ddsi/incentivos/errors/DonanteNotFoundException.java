package com.ddsi.incentivos.errors;

public class DonanteNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public DonanteNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public DonanteNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public DonanteNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public DonanteNotFoundException(Throwable cause) {
        super(cause);
    }
}
