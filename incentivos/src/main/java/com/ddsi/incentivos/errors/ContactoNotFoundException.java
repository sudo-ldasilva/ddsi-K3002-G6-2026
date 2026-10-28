package com.ddsi.incentivos.errors;

public class ContactoNotFoundException extends RuntimeException {
    // Default no-argument constructor
    public ContactoNotFoundException() {
        super();
    }

    // Constructor that accepts a custom error message
    public ContactoNotFoundException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public ContactoNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public ContactoNotFoundException(Throwable cause) {
        super(cause);
    }
}
