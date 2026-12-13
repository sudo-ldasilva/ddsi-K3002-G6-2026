package com.ddsi.frontend.service;

import com.ddsi.frontend.client.AutenticacionClient;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RegistroUsuariosServiceTest {

    private final DonacionesClient donaciones = mock(DonacionesClient.class);
    private final LogisticaClient logistica = mock(LogisticaClient.class);
    private final AutenticacionClient autenticacion = mock(AutenticacionClient.class);
    private final UsuarioActual usuarioActual = mock(UsuarioActual.class);
    private final RegistroUsuariosService servicio = new RegistroUsuariosService(donaciones, logistica, autenticacion, usuarioActual);

    private final UUID idUsuario = UUID.randomUUID();

    @BeforeEach
    void preparar() {
        when(usuarioActual.tokenDeAcceso()).thenReturn(Optional.of("token-admin"));
        when(autenticacion.crearUsuario(any(), anyString())).thenReturn(idUsuario);
    }

    private static CamionApi camion(String patente) {
        CamionApi c = new CamionApi();
        c.patente = patente;
        return c;
    }

    // ---------- Chofer ----------

    @Test
    void camionesRegistrados_ofreceTodosLosCamionesCargadosOrdenadosPorPatente() {
        when(logistica.camiones()).thenReturn(List.of(camion("ZZ999ZZ"), camion("AB123CD"), camion(null), camion("AA111AA")));

        List<String> patentes = servicio.camionesRegistrados().stream().map(c -> c.patente).toList();

        assertEquals(List.of("AA111AA", "AB123CD", "ZZ999ZZ"), patentes);
    }

    @Test
    void registrarChofer_creaElUsuarioChoferYLeAsociaLaPatenteComoReferencia() {
        when(logistica.camiones()).thenReturn(List.of(camion("AB123CD")));

        Optional<String> aviso = servicio.registrarChofer(new AltaChofer("Martín Gómez", " Martin@Correo.com ", "ab 123 cd"));

        assertTrue(aviso.isEmpty());
        verify(autenticacion).crearUsuario(new UsuarioPedido("martin@correo.com", "Martín Gómez", "CHOFER", null), "token-admin");
        verify(autenticacion).asignarReferencia(idUsuario, "AB123CD", "token-admin");
    }

    @Test
    void registrarChofer_conCamionInexistente_noCreaElUsuario() {
        when(logistica.camiones()).thenReturn(List.of(camion("AB123CD")));

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarChofer(new AltaChofer("Martín", "martin@correo.com", "ZZ999ZZ")));

        verify(autenticacion, never()).crearUsuario(any(), anyString());
    }

    @Test
    void registrarChofer_conEmailYaUsado_propagaElConflictoSinAsociarCamion() {
        when(logistica.camiones()).thenReturn(List.of(camion("AB123CD")));
        doThrow(HttpClientErrorException.create(HttpStatus.CONFLICT, "Conflict", null, null, null))
                .when(autenticacion).crearUsuario(any(), anyString());

        assertThrows(HttpClientErrorException.class,
                () -> servicio.registrarChofer(new AltaChofer("Martín", "martin@correo.com", "AB123CD")));

        verify(autenticacion, never()).asignarReferencia(any(), anyString(), anyString());
    }

    @Test
    void registrarChofer_siNoSePuedeAsociarElCamion_avisaQueElUsuarioQuedoCreado() {
        when(logistica.camiones()).thenReturn(List.of(camion("AB123CD")));
        doThrow(new ResourceAccessException("caído")).when(autenticacion).asignarReferencia(any(), anyString(), anyString());

        Optional<String> aviso = servicio.registrarChofer(new AltaChofer("Martín", "martin@correo.com", "AB123CD"));

        assertTrue(aviso.isPresent());
        assertTrue(aviso.get().contains("AB123CD"));
    }

    @Test
    void registrarChofer_sinSesion_noTocaNingunServicio() {
        when(usuarioActual.tokenDeAcceso()).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> servicio.registrarChofer(new AltaChofer("Martín", "martin@correo.com", "AB123CD")));

        verifyNoInteractions(logistica);
        verify(autenticacion, never()).crearUsuario(any(), anyString());
    }

    // ---------- Entidad beneficiaria ----------

    private static AltaEntidad entidad(String... emails) {
        return new AltaEntidad("Comedor Los Pibes", "Comedor comunitario", "+5491125608707",
                emails.length == 0 ? List.of("Repre@Correo.com") : List.of(emails),
                "Av. Córdoba", "Medrano", "", "3821", null, 1L);
    }

    @Test
    void registrarEntidad_conVariosRepresentantes_creaUnUsuarioPorCadaUnoConLaMismaEntidad() {
        UUID uuid = UUID.randomUUID();
        when(donaciones.crearEntidadBeneficiaria(any())).thenReturn(
                new EntidadBeneficiaria(uuid, "Comedor Los Pibes", "Comedor comunitario", "+5491125608707", null, List.of()));

        Optional<String> aviso = servicio.registrarEntidad(entidad("ana@correo.com", " Beto@Correo.com "));

        assertTrue(aviso.isEmpty());
        ArgumentCaptor<EntidadBeneficiariaPedido> pedido = ArgumentCaptor.forClass(EntidadBeneficiariaPedido.class);
        verify(donaciones).crearEntidadBeneficiaria(pedido.capture());
        assertEquals(List.of("ana@correo.com", "beto@correo.com"),
                pedido.getValue().representantes().stream().map(r -> r.contacto().direccion()).toList());
        verify(autenticacion).crearUsuario(new UsuarioPedido("ana@correo.com", "Comedor Los Pibes", "ENTIDAD_BENEFICIARIA", uuid), "token-admin");
        verify(autenticacion).crearUsuario(new UsuarioPedido("beto@correo.com", "Comedor Los Pibes", "ENTIDAD_BENEFICIARIA", uuid), "token-admin");
    }

    @Test
    void registrarEntidad_siFallaElUsuarioDeUnRepresentante_igualCreaElDeLosDemasYAvisaCuales() {
        when(donaciones.crearEntidadBeneficiaria(any())).thenReturn(
                new EntidadBeneficiaria(UUID.randomUUID(), "Comedor Los Pibes", "Comedor", "+5491125608707", null, List.of()));
        when(autenticacion.crearUsuario(any(), anyString())).thenAnswer(inv -> {
            String email = inv.getArgument(0, UsuarioPedido.class).email();
            if (email.startsWith("ana")) throw HttpClientErrorException.create(HttpStatus.CONFLICT, "Conflict", null, null, null);
            if (email.startsWith("beto")) throw new ResourceAccessException("caído");
            return UUID.randomUUID();
        });

        Optional<String> aviso = servicio.registrarEntidad(entidad("ana@correo.com", "beto@correo.com", "caro@correo.com"));

        verify(autenticacion, org.mockito.Mockito.times(3)).crearUsuario(any(), anyString());
        assertTrue(aviso.isPresent());
        assertTrue(aviso.get().contains("ya existe un usuario con el email ana@correo.com"));
        assertTrue(aviso.get().contains("no pudimos crear el usuario de beto@correo.com"));
        assertTrue(!aviso.get().contains("caro@correo.com"));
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
                new UsuarioPedido("repre@correo.com", "Comedor Los Pibes", "ENTIDAD_BENEFICIARIA", uuid), "token-admin");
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
