package com.ddsi.logistica.errors;

/** El camión ya tiene un chofer asignado (otro mail), o está dado de baja y no puede recibir uno. */
public class CamionConChoferException extends RuntimeException {
    public CamionConChoferException() {
        super();
    }

    public CamionConChoferException(String message) {
        super(message);
    }
}
