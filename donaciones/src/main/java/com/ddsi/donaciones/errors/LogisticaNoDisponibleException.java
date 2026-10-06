package com.ddsi.donaciones.errors;

public class LogisticaNoDisponibleException extends RuntimeException {

    public LogisticaNoDisponibleException(String message) {
        super(message);
    }

    public LogisticaNoDisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
