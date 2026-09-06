package com.ddsi.donaciones.errors;

public class DonacionNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public DonacionNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public DonacionNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public DonacionNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public DonacionNotFoundException(Throwable cause) {
        super(cause);
    }
}
