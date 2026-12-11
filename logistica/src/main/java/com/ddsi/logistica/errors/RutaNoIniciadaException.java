package com.ddsi.logistica.errors;

public class RutaNoIniciadaException extends RuntimeException {
    public RutaNoIniciadaException() {
        super();
    }

    public RutaNoIniciadaException(String message) {
        super(message);
    }
}
