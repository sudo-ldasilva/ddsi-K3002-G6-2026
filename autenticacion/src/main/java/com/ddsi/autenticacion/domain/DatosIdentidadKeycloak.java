package com.ddsi.autenticacion.domain;

import com.ddsi.autenticacion.errors.IngresoRechazadoException;

/**
 * Lo que Keycloak nos informa del usuario después del Social Login con Google.
 *
 * @param keycloakId     claim "sub" del id_token de Keycloak
 * @param email          claim "email"
 * @param emailVerificado claim "email_verified"
 * @param proveedor      claim "identity_provider" (mapper configurado en el realm)
 * @param nombre         claim "name"
 */
public record DatosIdentidadKeycloak(
        String keycloakId,
        String email,
        boolean emailVerificado,
        String proveedor,
        String nombre) {

    /** Valida que los datos alcancen para comparar contra nuestros registros. */
    public void validar(String proveedorRequerido) {
        if (email == null || email.isBlank()) {
            throw new IngresoRechazadoException(MotivoRechazo.EMAIL_NO_INFORMADO);
        }
        if (!emailVerificado) {
            throw new IngresoRechazadoException(MotivoRechazo.EMAIL_NO_VERIFICADO);
        }
        if (proveedorRequerido != null && !proveedorRequerido.isBlank()
                && !proveedorRequerido.equalsIgnoreCase(proveedor)) {
            throw new IngresoRechazadoException(MotivoRechazo.PROVEEDOR_NO_PERMITIDO);
        }
    }
}
