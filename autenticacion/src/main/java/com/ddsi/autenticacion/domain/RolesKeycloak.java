package com.ddsi.autenticacion.domain;

import com.ddsi.autenticacion.errors.IngresoRechazadoException;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.StreamSupport;

public final class RolesKeycloak {

    private RolesKeycloak() { }

    // roles del sistema que figuran en los realms claims, ignorando los internos de keycloack
    public static List<Rol> rolesDelSistema(Map<String, Object> claims) {
        if (claims == null || !(claims.get("realm_access") instanceof Map<?, ?> realm)) return List.of();
        if (!(realm.get("roles") instanceof Iterable<?> nombres)) return List.of();
        return StreamSupport.stream(nombres.spliterator(), false)
                .map(nombre -> nombre == null ? null : rolDesdeNombre(nombre.toString()))
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    /* solamente se puede tener un rol!!
    0 -> usuario no habilitado,
    más de uno -> rol inválido */
    public static Rol rolUnico(Map<String, Object> claims) {
        List<Rol> roles = rolesDelSistema(claims);
        if (roles.isEmpty()) throw new IngresoRechazadoException(MotivoRechazo.USUARIO_NO_REGISTRADO);
        if (roles.size() > 1) throw new IngresoRechazadoException(MotivoRechazo.ROL_INVALIDO);
        return roles.get(0);
    }

    /* El rol del sistema con ese nombre;
     devuelve null, si el nombre no es de ningún rol del sistema */
    public static Rol rolDesdeNombre(String nombre) {
        for (Rol rol : Rol.values()) {
            if (rol.name().equals(nombre)) return rol;
        }
        return null;
    }
}