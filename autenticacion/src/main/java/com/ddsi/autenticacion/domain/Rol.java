package com.ddsi.autenticacion.domain;


public enum Rol {
    ADMIN,
    DONANTE,
    ENTIDAD_BENEFICIARIA,
    CHOFER;

    public static Rol desdeNombre(String nombre) {
        for (Rol rol : values()) {
            if (rol.name().equals(nombre)) return rol;
        }
        return null;
    }
}
