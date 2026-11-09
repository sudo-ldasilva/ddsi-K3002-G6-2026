package com.ddsi.autenticacion.errors;

public class UnprocessableEntityException extends RuntimeException {
    public UnprocessableEntityException(String mensaje) {
        super(mensaje);
    }
}
