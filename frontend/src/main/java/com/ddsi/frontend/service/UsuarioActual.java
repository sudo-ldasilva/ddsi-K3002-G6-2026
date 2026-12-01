package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.DonanteApi;
import com.ddsi.frontend.client.DonacionesApiDTOs.EntidadBeneficiaria;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.security.SesionFrontend;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.Optional;
import java.util.UUID;

/**
 * Quién está usando el panel.
 * Con login: datos de la sesión obtenida del servicio de autenticación (nombre, email, rol y referencia_id).
 * Sin login (demostración): el donante/entidad de frontend.demo.* o el primero que devuelva el servicio de donaciones.
 */
@Service
public class UsuarioActual {

    public record Usuario(String nombre, String email, UUID referenciaId) {
        public String getIniciales() {
            if (nombre == null || nombre.isBlank()) return "?";
            StringBuilder ini = new StringBuilder();
            for (String parte : nombre.trim().split("\\s+")) {
                if (!parte.isEmpty() && ini.length() < 2) ini.append(Character.toUpperCase(parte.charAt(0)));
            }
            return ini.toString();
        }
    }

    private final boolean loginHabilitado;
    private final String demoDonante;
    private final String demoEntidad;
    private final DonacionesClient donaciones;
    private final SesionFrontend sesiones;

    public UsuarioActual(@Value("${frontend.login.habilitado:false}") boolean loginHabilitado,
                         @Value("${frontend.demo.donante-id:}") String demoDonante,
                         @Value("${frontend.demo.entidad-id:}") String demoEntidad,
                         DonacionesClient donaciones,
                         SesionFrontend sesiones) {
        this.loginHabilitado = loginHabilitado;
        this.demoDonante = demoDonante;
        this.demoEntidad = demoEntidad;
        this.donaciones = donaciones;
        this.sesiones = sesiones;
    }

    public boolean isLoginHabilitado() {
        return loginHabilitado;
    }

    /** Usuario logueado (solo con login habilitado). */
    public Optional<Usuario> logueado() {
        return sesiones.actual().map(s -> {
            String nombre = s.nombre() == null || s.nombre().isBlank() ? s.email() : s.nombre();
            return new Usuario(nombre, s.email(), comoUuid(s.referenciaId()));
        });
    }

    /** Donante del panel: el logueado o, en demostración, el configurado / el primero disponible. */
    public Optional<Usuario> donante() throws RestClientException {
        if (loginHabilitado) return logueado();
        UUID id = demoDonante.isBlank() ? null : UUID.fromString(demoDonante);
        for (DonanteApi d : donaciones.donantes()) {
            if (id == null || d.uuid().equals(id)) return Optional.of(new Usuario(d.getNombre(), d.mail(), d.uuid()));
        }
        return Optional.empty();
    }

    /** Entidad beneficiaria del panel: la del representante logueado o, en demostración, la configurada / la primera. */
    public Optional<Usuario> entidad() throws RestClientException {
        UUID id;
        if (loginHabilitado) {
            Optional<Usuario> u = logueado();
            if (u.isEmpty() || u.get().referenciaId() == null) return u;
            id = u.get().referenciaId();
        } else {
            id = demoEntidad.isBlank() ? null : UUID.fromString(demoEntidad);
        }
        for (EntidadBeneficiaria e : donaciones.entidadesBeneficiarias()) {
            if (id == null || e.id().equals(id)) return Optional.of(new Usuario(e.razonSocial(), null, e.id()));
        }
        return Optional.empty();
    }

    /** Token de acceso del usuario logueado (para llamar a la API de administración de usuarios). */
    public Optional<String> tokenDeAcceso() {
        return sesiones.tokenActual();
    }

    private static UUID comoUuid(String valor) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return UUID.fromString(valor);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
