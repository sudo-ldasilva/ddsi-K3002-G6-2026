package com.ddsi.logistica.errors;

public class ParadaFueraDeOrdenException extends RuntimeException {
    public ParadaFueraDeOrdenException() {
        super();
    }

    public ParadaFueraDeOrdenException(String message) {
        super(message);
    }
}
