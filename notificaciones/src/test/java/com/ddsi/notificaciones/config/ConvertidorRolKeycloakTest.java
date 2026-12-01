package com.ddsi.notificaciones.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests unitarios del mapeo realm_access.roles (Keycloak) -> ROLE_xxx. */
class ConvertidorRolKeycloakTest {

    private final SeguridadConfig.ConvertidorRolKeycloak convertidor = new SeguridadConfig.ConvertidorRolKeycloak();

    @Test
    void convierteSoloLosRolesConocidosDelRealm() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("usuario-1")
                .claim("realm_access", Map.of("roles", List.of("ADMIN", "DONANTE", "ENTIDAD_BENEFICIARIA", "OTRO")))
                .build();

        AbstractAuthenticationToken autenticacion = convertidor.convert(jwt);
        Set<String> roles = autenticacion.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        assertEquals(Set.of("ROLE_ADMIN", "ROLE_DONANTE", "ROLE_ENTIDAD_BENEFICIARIA"), roles);
        assertEquals("usuario-1", autenticacion.getName());
    }

    @Test
    void sinRealmAccessNoOtorgaRoles() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("usuario-2").build();

        assertTrue(convertidor.convert(jwt).getAuthorities().isEmpty());
    }
}
