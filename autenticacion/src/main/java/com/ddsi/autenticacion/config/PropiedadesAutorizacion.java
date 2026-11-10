package com.ddsi.autenticacion.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/** Propiedades "autorizacion.*" de application.properties. */
@ConfigurationProperties("autorizacion")
public record PropiedadesAutorizacion(
        String frontendUrl,
        Keycloak keycloak) {

    public record Keycloak(
            String registrationId,                  // id del registro OAuth2 de Spring
            String realm,                           // realm donatrack
            String urlInterna,                      // URL de Keycloak del sevicio
            String clientId,                        // cliente de Keycloak de este servicio
            String clientSecret,                    // secreto del cliente
            String idpHint,                         // proveedor al que Keycloak redirige
            List<String> proveedoresPermitidos,     // proveedores de Social Login aceptados
            String logoutUri) {                     // endpoint de logout OIDC de Keycloak

        public List<String> proveedoresPermitidos() {
            return proveedoresPermitidos == null ? List.of() : proveedoresPermitidos;
        }

        @Override
        public String toString() {
            return "Keycloak[registrationId=" + registrationId + ", realm=" + realm + ", urlInterna=" + urlInterna
                    + ", clientId=" + clientId + ", clientSecret=****, idpHint=" + idpHint
                    + ", proveedoresPermitidos=" + proveedoresPermitidos() + ", logoutUri=" + logoutUri + "]";
        }
    }
}

