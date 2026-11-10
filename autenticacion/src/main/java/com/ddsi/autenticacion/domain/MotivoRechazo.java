package com.ddsi.autenticacion.domain;

import java.util.Arrays;

public enum MotivoRechazo {
    EMAIL_NO_INFORMADO("email_no_informado", "Keycloak no informó un email para la cuenta."),
    EMAIL_NO_VERIFICADO("email_no_verificado", "El email de la cuenta de Google no está verificado."),
    PROVEEDOR_NO_PERMITIDO("proveedor_no_permitido", "Sólo se permite ingresar con Google."),
    USUARIO_NO_REGISTRADO("usuario_no_registrado", "Tu cuenta de Google no está habilitada en el sistema. Pedile al administrador que te dé de alta."),
    ROL_INVALIDO("rol_invalido", "Tu usuario tiene más de un rol asignado, y sólo se permite uno. Contactá al administrador.");

    private final String codigo;
    private final String descripcion;

    MotivoRechazo(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static MotivoRechazo desdeCodigo(String codigo) {
        return Arrays.stream(values())
                .filter(m -> m.codigo.equals(codigo))
                .findFirst()
                .orElse(null);
    }
}
