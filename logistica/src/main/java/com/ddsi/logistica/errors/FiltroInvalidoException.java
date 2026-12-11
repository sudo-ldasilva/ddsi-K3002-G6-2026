package com.ddsi.logistica.errors;

public class FiltroInvalidoException extends RuntimeException {
    public FiltroInvalidoException() {
        super();
    }

    public FiltroInvalidoException(String message) {
        super(message);
    }
}
