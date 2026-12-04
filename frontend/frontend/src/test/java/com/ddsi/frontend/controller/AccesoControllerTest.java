package com.ddsi.frontend.controller;

import com.ddsi.frontend.client.AutenticacionClient;
import com.ddsi.frontend.security.SesionFrontend;
import com.ddsi.frontend.security.SesionUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests unitarios del ingreso: el frontend delega el login en el servicio de autenticación. */
class AccesoControllerTest {

    private static final String COOKIES = "DONATRACK_AUTH_SESSION=abc";

    private AutenticacionClient autenticacion;
    private SesionFrontend sesiones;
    private AccesoController controlador;

    @BeforeEach
    void preparar() {
        autenticacion = mock(AutenticacionClient.class);
        sesiones = mock(SesionFrontend.class);
        controlador = new AccesoController(autenticacion, sesiones, "http://127.0.0.1:8085/", "keycloak");
    }

    @Test
    void iniciarSesionApuntaAlLoginDelServicioDeAutenticacion() {
        ExtendedModelMap modelo = new ExtendedModelMap();

        assertEquals("iniciar-sesion", controlador.iniciarSesion(modelo));
        assertEquals("http://127.0.0.1:8085/oauth2/authorization/keycloak", modelo.get("urlIngreso"));
    }

    @ParameterizedTest
    @CsvSource({
            "ADMIN,/admin/deposito",
            "ENTIDAD_BENEFICIARIA,/entidad/mis-necesidades",
            "DONANTE,/donante/mis-donaciones",
            "CHOFER,/chofer/mis-rutas",
            "DESCONOCIDO,/acceso-denegado"
    })
    void callbackGuardaLaSesionYRedirigeSegunElRol(String rol, String destino) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Cookie", COOKIES);
        SesionUsuario sesion = new SesionUsuario("token", "Bearer", Instant.now().plusSeconds(300),
                "id-1", "ana@mail.com", "Ana", rol, null);
        when(autenticacion.sesion(COOKIES)).thenReturn(sesion);

        String vista = controlador.callback(request, new RedirectAttributesModelMap());

        assertEquals("redirect:" + destino, vista);
        verify(sesiones).guardar(eq(request.getSession(false)), eq(sesion));
    }

    @Test
    void callbackSinCookieVuelveAlLoginConMensaje() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String vista = controlador.callback(request, redirect);

        assertEquals("redirect:/iniciar-sesion?error", vista);
        assertTrue(redirect.getFlashAttributes().containsKey("mensaje"));
        verify(sesiones).cerrar(request.getSession(false));
    }

    @Test
    void callbackQueFallaContraAutenticacionVuelveAlLogin() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Cookie", COOKIES);
        when(autenticacion.sesion(COOKIES)).thenThrow(new RestClientException("sin sesión"));
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String vista = controlador.callback(request, redirect);

        assertEquals("redirect:/iniciar-sesion?error", vista);
        assertTrue(redirect.getFlashAttributes().containsKey("mensaje"));
    }
}
