package com.ddsi.autenticacion.controller;

import com.ddsi.autenticacion.domain.RolesKeycloak;
import com.ddsi.autenticacion.dto.SesionResponseDTO;
import com.ddsi.autenticacion.service.GestorUsuarios;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

/**
 Devuelve el access token de Keycloak de la sesión actual junto con el rol.
 El token sólo vive en la sesión HTTP de este servicio (no se persiste). El rol se vuelve a leer del
 token en cada llamada, así que si Keycloak renueva el token se refleja un cambio de rol o de estado.
 */

@RestController
public class SesionController {

    private static final String REGISTRATION_ID = "keycloak";
    private static final long MARGEN_RENOVACION_SEGUNDOS = 30;

    private final JwtDecoder decodificador;
    private final OAuth2AuthorizedClientManager gestorClientes;

    public SesionController(JwtDecoder decodificador, OAuth2AuthorizedClientManager gestorClientes) {
        this.decodificador = decodificador;
        this.gestorClientes = gestorClientes;
    }

    @GetMapping("/sesion")
    public SesionResponseDTO sesion(Authentication autenticacion,
                                    HttpServletRequest request,
                                    HttpServletResponse response) {
        OAuth2AuthorizedClient cliente = autorizar(autenticacion, request, response);
        OAuth2AccessToken token = cliente.getAccessToken();
        Instant vence = token.getExpiresAt();
        if (vence != null && !Instant.now().isBefore(vence.minusSeconds(MARGEN_RENOVACION_SEGUNDOS))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "La sesión de Keycloak expiró; volvé a iniciar sesión.");
        }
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

    private OAuth2AuthorizedClient autorizar(Authentication autenticacion,
                                             HttpServletRequest request,
                                             HttpServletResponse response) {
        if (autenticacion == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No hay una sesión activa.");
        }
        try {
            OAuth2AuthorizedClient cliente = gestorClientes.authorize(
                    OAuth2AuthorizeRequest.withClientRegistrationId(REGISTRATION_ID)
                            .principal(autenticacion)
                            .attribute(HttpServletRequest.class.getName(), request)
                            .attribute(HttpServletResponse.class.getName(), response)
                            .build());
            if (cliente != null && cliente.getAccessToken() != null) {
                return cliente;
            }
        } catch (OAuth2AuthorizationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                    "No se pudo renovar la sesión de Keycloak.", e);
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                "No hay una sesión de Keycloak activa.");
    }
}
