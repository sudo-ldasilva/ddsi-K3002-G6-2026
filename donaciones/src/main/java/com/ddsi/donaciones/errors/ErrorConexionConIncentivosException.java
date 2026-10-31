package com.ddsi.donaciones.errors;

public class ErrorConexionConIncentivosException extends RuntimeException {
    // Default no-argument constructor
    public ErrorConexionConIncentivosException() {
        super();
    }

    // Constructor that accepts a custom error message
    public ErrorConexionConIncentivosException(String message) {
        super(message);
    }

    // Constructor that accepts a custom message and an underlying cause (exception chaining)
    public ErrorConexionConIncentivosException(String message, Throwable cause) {
        super(message, cause);
    }

    // Constructor that accepts only the underlying cause
    public ErrorConexionConIncentivosException(Throwable cause) {
        super(cause);
    }}
