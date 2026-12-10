package com.ddsi.autenticacion.domain;

import java.util.Map;

public final class CatalogoRechazos {

    private static final Map<MotivoRechazo, String> CODIGOS = Map.of(
            MotivoRechazo.EMAIL_NO_INFORMADO, "email_no_informado",
            MotivoRechazo.EMAIL_NO_VERIFICADO, "email_no_verificado",
            MotivoRechazo.PROVEEDOR_NO_PERMITIDO, "proveedor_no_permitido",
            MotivoRechazo.USUARIO_NO_REGISTRADO, "usuario_no_registrado",
            MotivoRechazo.ROL_INVALIDO, "rol_invalido");

    private static final Map<MotivoRechazo, String> DESCRIPCIONES = Map.of(
            MotivoRechazo.EMAIL_NO_INFORMADO, "Keycloak no informó un email para la cuenta.",
            MotivoRechazo.EMAIL_NO_VERIFICADO, "El email de la cuenta de Google no está verificado.",
            MotivoRechazo.PROVEEDOR_NO_PERMITIDO, "Sólo se permite ingresar con Google.",
            MotivoRechazo.USUARIO_NO_REGISTRADO, "Tu cuenta de Google no está habilitada en el sistema. Pedile al administrador que te dé de alta.",
            MotivoRechazo.ROL_INVALIDO, "Tu usuario tiene más de un rol asignado, y sólo se permite uno. Contactá al administrador.");

    private CatalogoRechazos() { }

    public static String codigoDe(MotivoRechazo motivo) {
        return CODIGOS.get(motivo);
    }

    public static String descripcionDe(MotivoRechazo motivo) {
        return DESCRIPCIONES.get(motivo);
    }

    public static MotivoRechazo motivoDesdeCodigo(String codigo) {
        for (MotivoRechazo motivo : MotivoRechazo.values()) {
            if (codigo != null && codigo.equals(CODIGOS.get(motivo))) return motivo;
        }
        return null;
    }
}