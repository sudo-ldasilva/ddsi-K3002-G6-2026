package com.ddsi.incentivos.errors;

public class DonacionIndependienteYaEntregadaException extends RuntimeException {
    // Default no-argument constructor
    public DonacionIndependienteYaEntregadaException() {
        super();
    }

    // Constructor that accepts a custom error message
    public DonacionIndependienteYaEntregadaException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public DonacionIndependienteYaEntregadaException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public DonacionIndependienteYaEntregadaException(Throwable cause) {
        super(cause);
    }}
