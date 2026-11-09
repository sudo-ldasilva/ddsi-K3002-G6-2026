package com.ddsi.autenticacion.errors;

public class UsuarioYaExistenteException extends RuntimeException {
    public UsuarioYaExistenteException(String email) {
        super("Ya existe un usuario con el email " + email);
    }
}
