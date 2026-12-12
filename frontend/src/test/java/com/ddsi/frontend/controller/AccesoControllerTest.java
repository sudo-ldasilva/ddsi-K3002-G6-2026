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
import java.util.Optional;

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
            "CHOFER,/chofer/mis-rutas"
    })
    void iniciarSesionConSesionActivaLlevaAlPanelDelRol(String rol, String panel) {
        SesionUsuario sesion = new SesionUsuario("token", "Bearer", Instant.now().plusSeconds(300),
                "id-1", "ana@mail.com", "Ana", rol, null);
        when(sesiones.actual()).thenReturn(Optional.of(sesion));
        when(sesiones.tokenActual()).thenReturn(Optional.of("token"));
        ExtendedModelMap modelo = new ExtendedModelMap();

        assertEquals("redirect:" + panel, controlador.iniciarSesion(modelo));
    }

    @Test
    void iniciarSesionConSesionVencidaQueNoSePuedeRenovarMuestraElIngreso() {
        SesionUsuario sesion = new SesionUsuario("token", "Bearer", Instant.now().minusSeconds(300),
                "id-1", "ana@mail.com", "Ana", "DONANTE", null);
        when(sesiones.actual()).thenReturn(Optional.of(sesion));
        when(sesiones.tokenActual()).thenReturn(Optional.empty());
        ExtendedModelMap modelo = new ExtendedModelMap();

        assertEquals("iniciar-sesion", controlador.iniciarSesion(modelo));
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
        SesionUsuario sesion = new SesionUsuario("token", "Bearer", Instant.now().plusSeconds(300),
                "id-1", "ana@mail.com", "Ana", rol, null);
        when(autenticacion.canjear("codigo-1")).thenReturn(new AutenticacionClient.CanjeIngreso(sesion, COOKIES));

        String vista = controlador.callback("codigo-1", request, new RedirectAttributesModelMap());

        assertEquals("redirect:" + destino, vista);
        verify(sesiones).guardar(eq(request.getSession(false)), eq(sesion));
        verify(sesiones).guardarCookieAutenticacion(eq(request.getSession(false)), eq(COOKIES));
    }

    @Test
    void callbackSinCodigoVuelveAlLoginConMensaje() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String vista = controlador.callback(null, request, redirect);

        assertEquals("redirect:/iniciar-sesion?error", vista);
        assertTrue(redirect.getFlashAttributes().containsKey("mensaje"));
    }

    @Test
    void callbackQueFallaContraAutenticacionVuelveAlLogin() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(autenticacion.canjear("vencido")).thenThrow(new RestClientException("código inválido"));
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        String vista = controlador.callback("vencido", request, redirect);

        assertEquals("redirect:/iniciar-sesion?error", vista);
        assertTrue(redirect.getFlashAttributes().containsKey("mensaje"));
    }
}