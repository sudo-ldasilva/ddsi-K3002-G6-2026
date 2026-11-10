package com.ddsi.autenticacion.security;

import com.ddsi.autenticacion.domain.MotivoRechazo;
import com.ddsi.autenticacion.domain.Rol;
import com.ddsi.autenticacion.domain.RolesKeycloak;
import com.ddsi.autenticacion.errors.IngresoRechazadoException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RolesKeycloakTest {

    private static Map<String, Object> claimsConRoles(String... roles) {
        return Map.of("realm_access", Map.of("roles", List.of(roles)));
    }

    @Test
    void unSoloRolDelSistemaEsValido() {
        assertEquals(Rol.CHOFER, RolesKeycloak.rolUnico(claimsConRoles("CHOFER")));
        assertEquals(Rol.ENTIDAD_BENEFICIARIA, RolesKeycloak.rolUnico(claimsConRoles("ENTIDAD_BENEFICIARIA")));
    }

    @Test
    void ignoraLosRolesInternosDeKeycloak() {
        assertEquals(Rol.DONANTE,
                RolesKeycloak.rolUnico(claimsConRoles("offline_access", "default-roles-donatrack", "DONANTE")));
    }

    @Test
    void sinRolSeRechazaComoUsuarioNoRegistrado() {
        IngresoRechazadoException e = assertThrows(IngresoRechazadoException.class,
                () -> RolesKeycloak.rolUnico(claimsConRoles("offline_access")));
        assertEquals(MotivoRechazo.USUARIO_NO_REGISTRADO, e.getMotivo());
        assertThrows(IngresoRechazadoException.class, () -> RolesKeycloak.rolUnico(Map.of()));
    }

    @Test
    void conMasDeUnRolSeRechazaComoRolInvalido() {
        IngresoRechazadoException e = assertThrows(IngresoRechazadoException.class,
                () -> RolesKeycloak.rolUnico(claimsConRoles("ADMIN", "DONANTE")));
        assertEquals(MotivoRechazo.ROL_INVALIDO, e.getMotivo());
    }

    @Test
    void elConvertidorDaAutoridadSoloConExactamenteUnRol() {
        ConvertidorRolKeycloak convertidor = new ConvertidorRolKeycloak();

        List<String> uno = convertidor.convert(jwt(claimsConRoles("ADMIN"))).getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList();
        assertEquals(List.of("ROLE_ADMIN"), uno);

        assertTrue(convertidor.convert(jwt(claimsConRoles("ADMIN", "CHOFER"))).getAuthorities().isEmpty());
        assertTrue(convertidor.convert(jwt(Map.of())).getAuthorities().isEmpty());
    }

    private static Jwt jwt(Map<String, Object> claims) {
        Jwt.Builder builder = Jwt.withTokenValue("token").header("alg", "RS256").subject("usuario-1")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(300));
        claims.forEach(builder::claim);
        return builder.build();
    }
}
