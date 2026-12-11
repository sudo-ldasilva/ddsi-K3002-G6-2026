package com.ddsi.logistica.errors;

public class RutaNoFinalizadaException extends RuntimeException {
    public RutaNoFinalizadaException() {
        super();
    }

    public RutaNoFinalizadaException(String message) {
        super(message);
    }
}
