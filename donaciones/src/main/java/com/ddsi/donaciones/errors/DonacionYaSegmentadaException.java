package com.ddsi.donaciones.errors;

public class DonacionYaSegmentadaException extends RuntimeException {
    // Default no-argument constructor
    public DonacionYaSegmentadaException() {
        super();
    }

    // Constructor that accepts a custom error message
    public DonacionYaSegmentadaException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public DonacionYaSegmentadaException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public DonacionYaSegmentadaException(Throwable cause) {
        super(cause);
    }}
