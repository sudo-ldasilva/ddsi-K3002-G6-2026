package com.ddsi.autenticacion.errors;

public class KeycloakNoDisponibleException extends RuntimeException {
    public KeycloakNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public KeycloakNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
