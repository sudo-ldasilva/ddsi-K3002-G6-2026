package com.ddsi.frontend.security;

import com.ddsi.frontend.client.AutenticacionClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.URI;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests unitarios del Bearer y de la renovación del token contra el servicio de autenticación. */
class SesionFrontendTest {

    private static final String COOKIES = "DONATRACK_AUTH_SESSION=abc";

    private final AutenticacionClient autenticacion = mock(AutenticacionClient.class);
    private final SesionFrontend sesiones = new SesionFrontend(autenticacion);

    @AfterEach
    void limpiarContexto() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void agregaElBearerDelUsuarioALlamarAUnaApi() throws Exception {
        MockHttpServletRequest http = requestConSesion(sesion("token-vigente", Instant.now().plusSeconds(300)));
        MockClientHttpRequest salida = new MockClientHttpRequest(HttpMethod.GET, URI.create("http://donaciones/donaciones"));

        sesiones.intercept(salida, new byte[0], (pedido, cuerpo) -> new MockClientHttpResponse(new byte[0], HttpStatus.OK));

        assertEquals("Bearer token-vigente", salida.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        assertEquals("token-vigente", http.getSession().getAttribute(SesionFrontend.ATRIBUTO) instanceof SesionUsuario s
                ? s.accessToken() : null);
    }

    @Test
    void renuevaElTokenVencidoContraAutenticacion() throws Exception {
        MockHttpServletRequest http = requestConSesion(sesion("token-vencido", Instant.now().minusSeconds(60)));
        SesionUsuario renovada = sesion("token-nuevo", Instant.now().plusSeconds(300));
        when(autenticacion.sesion(COOKIES)).thenReturn(renovada);
        MockClientHttpRequest salida = new MockClientHttpRequest(HttpMethod.GET, URI.create("http://donaciones/donaciones"));

        sesiones.intercept(salida, new byte[0], (pedido, cuerpo) -> new MockClientHttpResponse(new byte[0], HttpStatus.OK));

        assertEquals("Bearer token-nuevo", salida.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
        assertSame(renovada, http.getSession().getAttribute(SesionFrontend.ATRIBUTO));
        verify(autenticacion).sesion(COOKIES);
    }

    @Test
    void respetaUnAuthorizationYaPresente() throws Exception {
        requestConSesion(sesion("token-vigente", Instant.now().plusSeconds(300)));
        MockClientHttpRequest salida = new MockClientHttpRequest(HttpMethod.GET, URI.create("http://otra/api"));
        salida.getHeaders().setBearerAuth("token-explicito");

        sesiones.intercept(salida, new byte[0], (pedido, cuerpo) -> new MockClientHttpResponse(new byte[0], HttpStatus.OK));

        assertEquals("Bearer token-explicito", salida.getHeaders().getFirst(HttpHeaders.AUTHORIZATION));
    }

    private MockHttpServletRequest requestConSesion(SesionUsuario sesion) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        sesiones.guardar(request.getSession(true), sesion);
        sesiones.guardarCookieAutenticacion(request.getSession(), COOKIES);
        return request;
    }

    private static SesionUsuario sesion(String token, Instant expiraEn) {
        return new SesionUsuario(token, "Bearer", expiraEn, "id-1", "ana@mail.com", "Ana", "DONANTE", null);
    }
}
