package com.ddsi.logistica.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Controles de acceso que no se pueden expresar por URL (GraphQL usa un único endpoint) y datos que solo
 * puede ver un administrador, como el mail del chofer de cada camión.
 * <p>
 * Con {@code seguridad.jwt.habilitada=false} (modo demostración) todo queda abierto, igual que en
 * {@link SeguridadConfig}.
 */
@Component
public class AccesoAdmin {

    private static final String ROL_ADMIN = "ROLE_ADMIN";

    private final boolean seguridadHabilitada;

    public AccesoAdmin(@Value("${seguridad.jwt.habilitada:false}") boolean seguridadHabilitada) {
        this.seguridadHabilitada = seguridadHabilitada;
    }

    /** true si quien hace el pedido es administrador (o la seguridad está deshabilitada). */
    public boolean esAdmin() {
        if (!seguridadHabilitada) return true;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated()
                && auth.getAuthorities().stream().anyMatch(a -> ROL_ADMIN.equals(a.getAuthority()));
    }

    /** Rechaza la operación si quien hace el pedido no es administrador. */
    public void exigirAdmin() {
        if (!esAdmin()) throw new AccessDeniedException("Solo un administrador puede realizar esta operación");
    }

    /** El mail del chofer, o null si quien consulta no es administrador. */
    public String emailChoferVisible(String email) {
        return esAdmin() ? email : null;
    }
}
