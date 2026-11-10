package com.ddsi.autenticacion.domain;

import com.ddsi.autenticacion.errors.IngresoRechazadoException;

import java.util.List;
import java.util.Map;

/** Lee del token de Keycloak (claim realm_access.roles) los roles propios del sistema. */
public final class RolesKeycloak {

    private RolesKeycloak() { }

    /** Roles del sistema que figuran en los claims, ignorando los internos de Keycloak (offline_access, etc.). */
    public static List<Rol> rolesDelSistema(Map<String, Object> claims) {
        if (claims == null || !(claims.get("realm_access") instanceof Map<?, ?> realm)) return List.of();
        if (!(realm.get("roles") instanceof Iterable<?> nombres)) return List.of();
        return java.util.stream.StreamSupport.stream(nombres.spliterator(), false)
                .map(nombre -> nombre == null ? null : Rol.desdeNombre(nombre.toString()))
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
    }

    /** Exige exactamente un rol: 0 -> usuario no habilitado, más de uno -> rol inválido. */
    public static Rol rolUnico(Map<String, Object> claims) {
        List<Rol> roles = rolesDelSistema(claims);
        if (roles.isEmpty()) throw new IngresoRechazadoException(MotivoRechazo.USUARIO_NO_REGISTRADO);
        if (roles.size() > 1) throw new IngresoRechazadoException(MotivoRechazo.ROL_INVALIDO);
        return roles.get(0);
    }
}
