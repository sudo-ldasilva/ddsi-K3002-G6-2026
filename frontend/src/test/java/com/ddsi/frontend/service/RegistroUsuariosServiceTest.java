package com.ddsi.frontend.service;

import com.ddsi.frontend.client.AutenticacionClient;
import com.ddsi.frontend.client.AutenticacionClient.UsuarioApi;
import com.ddsi.frontend.client.AutenticacionClient.UsuarioPedido;
import com.ddsi.frontend.client.DonacionesApiDTOs.EntidadBeneficiaria;
import com.ddsi.frontend.client.DonacionesApiDTOs.EntidadBeneficiariaPedido;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.client.LogisticaClient.CamionApi;
import com.ddsi.frontend.service.RegistroUsuariosService.AltaChofer;
import com.ddsi.frontend.service.RegistroUsuariosService.AltaEntidad;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegistroUsuariosServiceTest {

    private final DonacionesClient donaciones = mock(DonacionesClient.class);
    private final LogisticaClient logistica = mock(LogisticaClient.class);
    private final AutenticacionClient autenticacion = mock(AutenticacionClient.class);
    private final UsuarioActual usuarioActual = mock(UsuarioActual.class);
    private final RegistroUsuariosService servicio = new RegistroUsuariosService(donaciones, logistica, autenticacion, usuarioActual);

    @BeforeEach
    void preparar() {
        when(usuarioActual.tokenDeAcceso()).thenReturn(Optional.of("token-admin"));
    }

    private static CamionApi camion(String patente, String email) {
        CamionApi c = new CamionApi();
        c.patente = patente;
        c.email = email;
        return c;
    }

    // ---------- Chofer ----------

    @Test
    void camionesSinChofer_dejaAfueraLosQueYaTienenChoferYOrdenaPorPatente() {
        when(logistica.camiones()).thenReturn(List.of(camion("ZZ999ZZ", null), camion("AB123CD", "otro@correo.com"), camion("AA111AA", " ")));

        List<String> patentes = servicio.camionesSinChofer().stream().map(c -> c.patente).toList();

        assertEquals(List.of("AA111AA", "ZZ999ZZ"), patentes);
    }

    @Test
    void registrarChofer_asignaElMailAlCamionYCreaElUsuarioConLaPatenteComoReferencia() {
        when(logistica.camiones()).thenReturn(List.of(camion("AB123CD", null)));

        servicio.registrarChofer(new AltaChofer("Martín Gómez", " Martin@Correo.com ", "ab 123 cd"));

        verify(logistica).asignarChofer("AB123CD", "martin@correo.com");
        verify(autenticacion).crearUsuario(new UsuarioPedido("martin@correo.com", "Martín Gómez", "CHOFER", "AB123CD"), "token-admin");
    }

    @Test
    void registrarChofer_conCamionOcupado_noAsignaNiCreaUsuario() {
        when(logistica.camiones()).thenReturn(List.of(camion("AB123CD", "otro@correo.com")));

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarChofer(new AltaChofer("Martín", "martin@correo.com", "AB123CD")));

        verify(logistica, never()).asignarChofer(anyString(), anyString());
        verify(autenticacion, never()).crearUsuario(any(), anyString());
    }

    @Test
    void camionesSinChofer_dejaAfueraLasPatentesDeChoferesYaRegistradosEnAutenticacion() {
        when(logistica.camiones()).thenReturn(List.of(camion("AB123CD", null), camion("ZZ999ZZ", null), camion("CC333CC", null)));
        when(autenticacion.listarUsuarios("token-admin")).thenReturn(List.of(
                new UsuarioApi("viejo@correo.com", "CHOFER", "ab 123 cd", true),
                new UsuarioApi("baja@correo.com", "CHOFER", "CC333CC", false),
                new UsuarioApi("donante@correo.com", "DONANTE", "ZZ999ZZ", true)));

        List<String> patentes = servicio.camionesSinChofer().stream().map(c -> c.patente).toList();

        assertEquals(List.of("CC333CC", "ZZ999ZZ"), patentes);
    }

    @Test
    void camionesSinChofer_siAutenticacionNoResponde_filtraSoloPorElMailDelCamion() {
        when(logistica.camiones()).thenReturn(List.of(camion("AB123CD", null)));
        when(autenticacion.listarUsuarios(anyString())).thenThrow(new ResourceAccessException("caído"));

        assertEquals(1, servicio.camionesSinChofer().size());
    }

    @Test
    void registrarChofer_conCamionDeUnChoferAnteriorSinMailEnLogistica_noAsignaNiCreaUsuario() {
        when(logistica.camiones()).thenReturn(List.of(camion("AB123CD", null)));
        when(autenticacion.listarUsuarios("token-admin")).thenReturn(List.of(new UsuarioApi("viejo@correo.com", "CHOFER", "AB123CD", true)));

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarChofer(new AltaChofer("Martín", "martin@correo.com", "AB123CD")));

        verify(logistica, never()).asignarChofer(anyString(), anyString());
        verify(autenticacion, never()).crearUsuario(any(), anyString());
    }

    @Test
    void registrarChofer_siNoSePuedeCrearElUsuario_liberaElCamion() {
        when(logistica.camiones()).thenReturn(List.of(camion("AB123CD", null)));
        doThrow(HttpClientErrorException.create(HttpStatus.CONFLICT, "Conflict", null, null, null))
                .when(autenticacion).crearUsuario(any(), anyString());

        assertThrows(HttpClientErrorException.class,
                () -> servicio.registrarChofer(new AltaChofer("Martín", "martin@correo.com", "AB123CD")));

        verify(logistica).asignarChofer("AB123CD", "martin@correo.com");
        verify(logistica).asignarChofer(eq("AB123CD"), isNull());
    }

    @Test
    void registrarChofer_sinSesion_noTocaNingunServicio() {
        when(usuarioActual.tokenDeAcceso()).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> servicio.registrarChofer(new AltaChofer("Martín", "martin@correo.com", "AB123CD")));

        verify(logistica, never()).camiones();
    }

    // ---------- Entidad beneficiaria ----------

    private static AltaEntidad entidad() {
        return new AltaEntidad("Comedor Los Pibes", "Comedor comunitario", "+5491125608707", "Repre@Correo.com",
                "Av. Córdoba", "Medrano", "", "3821", null, 1L);
    }

    @Test
    void registrarEntidad_creaLaEntidadConSuRepresentanteYElUsuarioConSuUuid() {
        UUID uuid = UUID.randomUUID();
        when(donaciones.crearEntidadBeneficiaria(any())).thenReturn(
                new EntidadBeneficiaria(uuid, "Comedor Los Pibes", "Comedor comunitario", "+5491125608707", null, List.of()));

        Optional<String> aviso = servicio.registrarEntidad(entidad());

        assertTrue(aviso.isEmpty());
        ArgumentCaptor<EntidadBeneficiariaPedido> pedido = ArgumentCaptor.forClass(EntidadBeneficiariaPedido.class);
        verify(donaciones).crearEntidadBeneficiaria(pedido.capture());
        assertEquals("repre@correo.com", pedido.getValue().representantes().get(0).contacto().direccion());
        assertEquals("MAIL", pedido.getValue().representantes().get(0).contacto().tipoContacto());
        assertEquals(null, pedido.getValue().direccion().calleEntre2());
        verify(autenticacion).crearUsuario(
                new UsuarioPedido("repre@correo.com", "Comedor Los Pibes", "ENTIDAD_BENEFICIARIA", uuid.toString()), "token-admin");
    }

    @Test
    void registrarEntidad_conEmailYaUsado_avisaQueLaEntidadQuedoRegistrada() {
        when(donaciones.crearEntidadBeneficiaria(any())).thenReturn(
                new EntidadBeneficiaria(UUID.randomUUID(), "Comedor Los Pibes", "Comedor", "+5491125608707", null, List.of()));
        doThrow(HttpClientErrorException.create(HttpStatus.CONFLICT, "Conflict", null, null, null))
                .when(autenticacion).crearUsuario(any(), anyString());

        Optional<String> aviso = servicio.registrarEntidad(entidad());

        assertTrue(aviso.isPresent());
        assertTrue(aviso.get().contains("ya existe un usuario"));
    }
}
