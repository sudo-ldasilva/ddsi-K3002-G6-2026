package com.ddsi.logistica;

import com.ddsi.logistica.config.AccesoAdmin;
import com.ddsi.logistica.graphql.LogisticaGraphQlController;
import com.ddsi.logistica.service.GestorCamion;
import com.ddsi.logistica.service.GestorEntrega;
import com.ddsi.logistica.service.GestorRuta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class AccesoAdminTest {

    private final AccesoAdmin conSeguridad = new AccesoAdmin(true);

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private static void ingresarCon(String rol) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "usuario", null, List.of(new SimpleGrantedAuthority("ROLE_" + rol))));
    }

    @Test
    void sinSeguridad_todoQuedaAbierto() {
        AccesoAdmin demo = new AccesoAdmin(false);

        assertEquals("chofer@correo.com", demo.emailChoferVisible("chofer@correo.com"));
        assertDoesNotThrow(demo::exigirAdmin);
    }

    @Test
    void elMailDelChoferSoloLoVeUnAdministrador() {
        assertNull(conSeguridad.emailChoferVisible("chofer@correo.com"));

        ingresarCon("CHOFER");
        assertNull(conSeguridad.emailChoferVisible("chofer@correo.com"));

        ingresarCon("ADMIN");
        assertEquals("chofer@correo.com", conSeguridad.emailChoferVisible("chofer@correo.com"));
    }

    @Test
    void lasMutationsDeCamionesRechazanAQuienNoEsAdministrador() {
        GestorCamion gestorCamion = mock(GestorCamion.class);
        LogisticaGraphQlController controller = new LogisticaGraphQlController(
                gestorCamion, mock(GestorEntrega.class), mock(GestorRuta.class), conSeguridad);
        ingresarCon("ENTIDAD_BENEFICIARIA");

        assertThrows(AccessDeniedException.class, () -> controller.asignarChofer("AB123CD", "otro@correo.com"));
        assertThrows(AccessDeniedException.class, () -> controller.eliminarCamion("AB123CD"));
        verify(gestorCamion, never()).asignarChofer(any(), any());
        verify(gestorCamion, never()).eliminarCamion(any());

        ingresarCon("ADMIN");
        controller.asignarChofer("AB123CD", "chofer@correo.com");
        verify(gestorCamion).asignarChofer("AB123CD", "chofer@correo.com");
    }
}
