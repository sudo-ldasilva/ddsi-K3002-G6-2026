package com.ddsi.donaciones.errors;

public class GeolocalizadorCaidoException extends RuntimeException {
    // Default no-argument constructor
    public GeolocalizadorCaidoException() {
        super();
    }

    // Constructor that accepts a custom error message
    public GeolocalizadorCaidoException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public GeolocalizadorCaidoException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public GeolocalizadorCaidoException(Throwable cause) {
        super(cause);
    }}
