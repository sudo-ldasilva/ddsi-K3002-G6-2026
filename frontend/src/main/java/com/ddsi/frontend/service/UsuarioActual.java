package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.DonanteDetalle;
import com.ddsi.frontend.client.DonacionesApiDTOs.EntidadBeneficiaria;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.security.SesionFrontend;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

import java.util.Optional;
import java.util.UUID;

/**
 * Quién está usando el panel: datos de la sesión obtenida del servicio de autenticación
 * (nombre, email, rol y referencia_id).
 */
@Service
public class UsuarioActual {

    public record Usuario(String nombre, String email, String referencia, UUID referenciaUuid) {
        public String getIniciales() {
            if (nombre == null || nombre.isBlank()) return "?";
            StringBuilder ini = new StringBuilder();
            for (String parte : nombre.trim().split("\\s+")) {
                if (!parte.isEmpty() && ini.length() < 2) ini.append(Character.toUpperCase(parte.charAt(0)));
            }
            return ini.toString();
        }
    }

    private final DonacionesClient donaciones;
    private final SesionFrontend sesiones;

    public UsuarioActual(DonacionesClient donaciones, SesionFrontend sesiones) {
        this.donaciones = donaciones;
        this.sesiones = sesiones;
    }

    /** Usuario logueado. */
    public Optional<Usuario> logueado() {
        return sesiones.actual().map(s -> {
            String nombre = s.nombre() == null || s.nombre().isBlank() ? s.email() : s.nombre();
            return new Usuario(nombre, s.email(), s.referenciaId(), comoUuid(s.referenciaId()));
        });
    }

    /**
     * Donante del panel: el usuario logueado, con el nombre registrado en el servicio de donaciones
     * (GET /donantes/{uuid}). Si el token no trae referencia o donaciones no responde, queda el de la sesión.
     */
    public Optional<Usuario> donante() {
        Optional<Usuario> u = logueado();
        if (u.isEmpty() || u.get().referenciaUuid() == null) return u;
        try {
            DonanteDetalle d = donaciones.donante(u.get().referenciaUuid());
            if (d != null && d.getNombre() != null && !d.getNombre().isBlank()) {
                return Optional.of(new Usuario(d.getNombre(), u.get().email(), u.get().referencia(), u.get().referenciaUuid()));
            }
        } catch (RestClientException e) {
            // se usa el nombre de la sesión
        }
        return u;
    }

    /**
     * Entidad beneficiaria del panel: la del representante logueado (referencia_id del token),
     * pedida directamente con GET /entidadesBeneficiarias/{uuid}. Vacío si no tiene referencia o no existe (404).
     */
    public Optional<Usuario> entidad() throws RestClientException {
        Optional<Usuario> u = logueado();
        if (u.isEmpty() || u.get().referenciaUuid() == null) return Optional.empty();
        UUID id = u.get().referenciaUuid();
        try {
            EntidadBeneficiaria e = donaciones.entidadBeneficiaria(id);
            return e == null ? Optional.empty() : Optional.of(new Usuario(e.razonSocial(), null, id.toString(), id));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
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
