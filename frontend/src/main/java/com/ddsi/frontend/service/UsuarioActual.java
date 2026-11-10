package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.DonanteApi;
import com.ddsi.frontend.client.DonacionesApiDTOs.EntidadBeneficiaria;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.config.SeguridadConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.Optional;
import java.util.UUID;

/**
 * Quién está usando el panel.
 * Con login: datos del token del servicio de autenticación (nombre, email, roles y referencia_id).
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
    private final OAuth2AuthorizedClientService clientesAutorizados;

    public UsuarioActual(@Value("${frontend.login.habilitado:false}") boolean loginHabilitado,
                         @Value("${frontend.demo.donante-id:}") String demoDonante,
                         @Value("${frontend.demo.entidad-id:}") String demoEntidad,
                         DonacionesClient donaciones,
                         OAuth2AuthorizedClientService clientesAutorizados) {
        this.loginHabilitado = loginHabilitado;
        this.demoDonante = demoDonante;
        this.demoEntidad = demoEntidad;
        this.donaciones = donaciones;
        this.clientesAutorizados = clientesAutorizados;
    }

    public boolean isLoginHabilitado() {
        return loginHabilitado;
    }

    /** Usuario logueado (solo con login habilitado). */
    public Optional<Usuario> logueado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof OidcUser oidc)) return Optional.empty();
        String nombre = oidc.getClaimAsString("nombre");
        if (nombre == null) nombre = oidc.getFullName();
        if (nombre == null) nombre = oidc.getEmail();
        String referencia = oidc.getClaimAsString("referencia_id");
        return Optional.of(new Usuario(nombre, oidc.getEmail(), referencia == null ? null : UUID.fromString(referencia)));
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
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!loginHabilitado || auth == null) return Optional.empty();
        OAuth2AuthorizedClient cliente = clientesAutorizados.loadAuthorizedClient(SeguridadConfig.REGISTRO, auth.getName());
        return Optional.ofNullable(cliente).map(c -> c.getAccessToken().getTokenValue());
    }
}
