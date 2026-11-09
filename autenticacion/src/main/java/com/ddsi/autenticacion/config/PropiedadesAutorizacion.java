package com.ddsi.autenticacion.config;

import com.ddsi.autenticacion.domain.Rol;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;
import java.util.Set;

/** Propiedades "autorizacion.*" de application.properties. */
@ConfigurationProperties("autorizacion")
public record PropiedadesAutorizacion(
        String issuer,
        String frontendUrl,
        Keycloak keycloak,
        Clientes clientes,
        Tokens tokens,
        List<UsuarioInicial> usuariosIniciales) {

    public record Keycloak(
            String registrationId,
            String clientId,
            String idpHint,
            String proveedorRequerido,
            String logoutUri) { }

    public record Clientes(ClienteWeb frontend, ClienteServicio servicios) { }

    public record ClienteWeb(String id, String secreto, String redirectUri, String postLogoutRedirectUri) { }

    public record ClienteServicio(String id, String secreto) { }

    public record Tokens(Duration accessToken, Duration refreshToken) { }

    public record UsuarioInicial(String email, String nombre, Set<Rol> roles) { }

    public List<UsuarioInicial> usuariosIniciales() {
        return usuariosIniciales == null ? List.of() : usuariosIniciales;
    }
}
