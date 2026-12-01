package com.ddsi.autenticacion.controller;

import com.ddsi.autenticacion.domain.Rol;
import com.ddsi.autenticacion.dto.SesionResponseDTO;
import com.ddsi.autenticacion.service.GestorUsuarios;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SesionControllerTest {

    private final JwtDecoder decodificador = mock(JwtDecoder.class);
    private final OAuth2AuthorizedClientManager gestor = mock(OAuth2AuthorizedClientManager.class);
    private final SesionController controlador = new SesionController(decodificador, gestor);
    private final HttpServletRequest request = mock(HttpServletRequest.class);
    private final HttpServletResponse response = mock(HttpServletResponse.class);
    private final Authentication autenticacion =
            new UsernamePasswordAuthenticationToken("sub", "n/a", List.of());

    @Test
    void devuelveElTokenVigenteYLosDatosDelUsuario() {
        Instant vence = Instant.now().plusSeconds(300);
        when(gestor.authorize(any())).thenReturn(cliente("token", vence));
        when(decodificador.decode("token")).thenReturn(jwt(vence));

        SesionResponseDTO sesion = controlador.sesion(autenticacion, request, response);

        assertEquals("token", sesion.accessToken());
        assertEquals("Bearer", sesion.tokenType());
        assertEquals("sub", sesion.id());
        assertEquals("donante@test", sesion.email());
        assertEquals("Donante", sesion.nombre());
        assertEquals(Rol.DONANTE, sesion.rol());
        assertEquals("donante-1", sesion.referenciaId());

        ArgumentCaptor<OAuth2AuthorizeRequest> captor = ArgumentCaptor.forClass(OAuth2AuthorizeRequest.class);
        verify(gestor).authorize(captor.capture());
        assertEquals("keycloak", captor.getValue().getClientRegistrationId());
        assertSame(autenticacion, captor.getValue().getPrincipal());
        assertSame(request, captor.getValue().getAttribute(HttpServletRequest.class.getName()));
        assertSame(response, captor.getValue().getAttribute(HttpServletResponse.class.getName()));
    }

    @Test
    void rechazaElTokenVencidoAunqueNoSeHayaPodidoRenovar() {
        when(gestor.authorize(any())).thenReturn(cliente("token", Instant.now().minusSeconds(60)));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controlador.sesion(autenticacion, request, response));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
        verifyNoInteractions(decodificador);
    }

    @Test
    void devuelveNoAutorizadoSiNoHayCliente() {
        when(gestor.authorize(any())).thenReturn(null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> controlador.sesion(autenticacion, request, response));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
        verifyNoInteractions(decodificador);
    }

    private static OAuth2AuthorizedClient cliente(String token, Instant vence) {
        ClientRegistration registro = ClientRegistration.withRegistrationId("keycloak")
                .clientId("cliente")
                .clientSecret("secreto")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .authorizationUri("http://keycloak.test/auth")
                .tokenUri("http://keycloak.test/token")
                .build();
        OAuth2AccessToken accessToken = new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER, token, vence.minusSeconds(3600), vence);
        return new OAuth2AuthorizedClient(registro, "sub", accessToken);
    }

    private static Jwt jwt(Instant vence) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("sub")
                .claim("email", "donante@test")
                .claim("name", "Donante")
                .claim("realm_access", Map.of("roles", List.of("DONANTE")))
                .claim(GestorUsuarios.ATRIBUTO_REFERENCIA, "donante-1")
                .issuedAt(Instant.now().minusSeconds(60))
                .expiresAt(vence)
                .build();
    }
}
