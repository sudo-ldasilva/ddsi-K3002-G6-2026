package com.ddsi.logistica.errors;

public class PlazoDeConfirmacionVencidoException extends RuntimeException {
    public PlazoDeConfirmacionVencidoException() {
        super();
    }

    public PlazoDeConfirmacionVencidoException(String message) {
        super(message);
    }
}
