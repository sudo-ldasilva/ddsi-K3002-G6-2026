package com.ddsi.autenticacion.errors;

public class UsuarioDeshabilitadoException extends RuntimeException {
    public UsuarioDeshabilitadoException() {
        super("Usuario deshabilitado");
    }
}
