package com.ddsi.autenticacion.controller;

import com.ddsi.autenticacion.domain.RolesKeycloak;
import com.ddsi.autenticacion.dto.SesionResponseDTO;
import com.ddsi.autenticacion.service.GestorUsuarios;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 Devuelve el access token de Keycloak de la sesión actual junto con el rol.
 El token sólo vive en la sesión HTTP de este servicio (no se persiste). El rol se vuelve a leer del
 token en cada llamada, así que si Keycloak renueva el token se refleja un cambio de rol o de estado.
 */

@RestController
public class SesionController {

    private final JwtDecoder decodificador;

    public SesionController(JwtDecoder decodificador) {
        this.decodificador = decodificador;
    }

    @GetMapping("/sesion")
    public SesionResponseDTO sesion(@RegisteredOAuth2AuthorizedClient("keycloak") OAuth2AuthorizedClient cliente) {
        OAuth2AccessToken token = cliente.getAccessToken();
        Jwt jwt = decodificador.decode(token.getTokenValue());
        return new SesionResponseDTO(
                token.getTokenValue(),
                "Bearer",
                token.getExpiresAt(),
                jwt.getSubject(),
                jwt.getClaimAsString("email"),
                jwt.getClaimAsString("name"),
                RolesKeycloak.rolUnico(jwt.getClaims()),
                jwt.getClaimAsString(GestorUsuarios.ATRIBUTO_REFERENCIA));
    }
}
