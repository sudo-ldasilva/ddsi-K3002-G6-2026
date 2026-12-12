package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ddsi.logistica.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.domain.Notificacion.TipoNotificacion;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.dto.DonacionIndependienteDTO;
import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.errors.RutaNotFoundException;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.DonacionIndependienteRepository;
import com.ddsi.logistica.repository.NotificacionesRepository;
import com.ddsi.logistica.repository.ParadaRepository;
import com.ddsi.logistica.repository.RutaRepository;
import com.ddsi.logistica.repository.EntregaRepository;

/**
 * Tests unitarios de GestorRuta. Todos sus colaboradores (gestores, repositorios, mapper y
 * la estrategia de cálculo de rutas) están mockeados con Mockito: no hace falta MongoDB, RabbitMQ ni Valhalla.
 */
@ExtendWith(MockitoExtension.class)
class GestorRutaTest {
    @Mock private GestorCamion gestorCamion;
    @Mock private GestorEntrega gestorEntrega;
    @Mock private GestorDireccion gestorDireccion;
    @Mock private DonacionIndependienteRepository donacionIndependienteRepository;
    @Mock private NotificacionesRepository notificacionesRepository;
    @Mock private RutaRepository rutaRepository;
    @Mock private ParadaRepository paradaRepository;
    @Mock private EntregaRepository entregaRepository;
    @Mock private Mapper mapper;
    @Mock private ArmadorDeEntregas armadorDeEntregas;
    @Mock private ArmadorDeRuta armadorDeRuta;      // <- mock

    private GestorRuta gestor;

    private Direccion deposito;
    private Direccion dirA;
    private Camion camion;

    @BeforeEach
    void setUp() {
        gestor = new GestorRuta(gestorCamion, gestorEntrega, gestorDireccion, donacionIndependienteRepository,
                notificacionesRepository, rutaRepository, mapper, armadorDeEntregas, armadorDeRuta, entregaRepository);
        deposito = new Direccion(UUID.randomUUID(), "Mercedes 1951", "CABA", "Argentina");
        dirA = new Direccion(UUID.randomUUID(), "Av. Medrano 951", "CABA", "Argentina");
        camion = new Camion("AAA111", 100f, 1000f, 3f, true);
    }

    private DonacionIndependienteDTO donacionDTO(float peso) {
        return new DonacionIndependienteDTO(UUID.randomUUID(), peso, 1f, UUID.randomUUID(), UUID.randomUUID(), "Entidad A", dirA, deposito);
    }

    /** Ruta con una parada a la entidad A que lleva una entrega con las donaciones indicadas. */
    private Ruta rutaConUnaEntrega(Entrega entrega) {
        Parada parada = new Parada(new ArrayList<>(List.of(entrega)), dirA, null);
        return new Ruta(new ArrayList<>(List.of(parada)), camion, LocalDate.now());
    }

    // ================================================================ crearRutas

    @Test
    void crearRutas_persisteLasDonacionesArmaEntregasYGuardaRutasParadasYEntregasActualizadas() {
        DonacionIndependienteDTO dto1 = donacionDTO(10);
        DonacionIndependienteDTO dto2 = donacionDTO(20);
        when(gestorDireccion.getDireccion(any(Direccion.class))).thenAnswer(inv -> inv.getArgument(0));

        List<Camion> disponibles = List.of(camion);
        when(gestorCamion.getCamionesDisponibles()).thenReturn(disponibles);

        Entrega entrega = new Entrega(new ArrayList<>(), "Entidad A", UUID.randomUUID(), UUID.randomUUID(), dirA, deposito, 30f, 2f);
        ArrayList<Entrega> pendientes = new ArrayList<>(List.of(entrega));
        when(gestorEntrega.obtenerEntregasPendientes()).thenReturn(pendientes);

        Ruta ruta = rutaConUnaEntrega(entrega);
        Parada _ = ruta.getParadas().get(0);
        when(armadorDeRuta.crearRuta(pendientes, disponibles)).thenReturn(List.of(ruta));
        RutaDTO rutaDTO = new RutaDTO(ruta.getUuid(), new ArrayList<>(), camion, LocalDate.now());
        when(mapper.toDTO(ruta)).thenReturn(rutaDTO);

        ArrayList<RutaDTO> resultado = gestor.crearRutas(List.of(dto1, dto2));

        assertEquals(List.of(rutaDTO), resultado);

        // Se guardaron las 2 donaciones independientes con los datos del DTO
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Iterable<DonacionIndependiente>> guardadas = ArgumentCaptor.forClass(Iterable.class);
        verify(donacionIndependienteRepository).saveAll(guardadas.capture());
        List<DonacionIndependiente> donaciones = new ArrayList<>();
        guardadas.getValue().forEach(donaciones::add);
        assertEquals(2, donaciones.size());
        assertEquals(dto1.getUuid(), donaciones.get(0).getUuid());
        assertEquals(20f, donaciones.get(1).getPeso());

        // Las entregas se arman ANTES de pedir las pendientes, y recién después se calculan las rutas
        InOrder orden = inOrder(donacionIndependienteRepository, armadorDeEntregas, gestorEntrega, armadorDeRuta);
        orden.verify(donacionIndependienteRepository).saveAll(any());
        orden.verify(armadorDeEntregas).armarEntregas(any());
        orden.verify(gestorEntrega).obtenerEntregasPendientes();
        orden.verify(armadorDeRuta).crearRuta(pendientes, disponibles);
    }

    @Test
    void crearRutas_sinCamionesDisponibles_noGuardaParadasNiDevuelveRutas() {
        when(gestorDireccion.getDireccion(any(Direccion.class))).thenAnswer(inv -> inv.getArgument(0));
        List<Camion> sinCamiones = new ArrayList<>();
        when(gestorCamion.getCamionesDisponibles()).thenReturn(sinCamiones);
        ArrayList<Entrega> pendientes = new ArrayList<>();
        when(gestorEntrega.obtenerEntregasPendientes()).thenReturn(pendientes);
        when(armadorDeRuta.crearRuta(pendientes, sinCamiones)).thenReturn(new ArrayList<>());

        ArrayList<RutaDTO> resultado = gestor.crearRutas(List.of(donacionDTO(10)));

        assertTrue(resultado.isEmpty());
        verify(paradaRepository, never()).save(any());
        verify(gestorEntrega, never()).actualizarEntrega(any());
    }

    // ================================================================ buscarRuta / getMapa

    @Test
    void buscarRuta_existente_laDevuelve() {
        Ruta ruta = new Ruta(new ArrayList<>(), camion, LocalDate.now());
        when(rutaRepository.findById(ruta.getUuid())).thenReturn(Optional.of(ruta));

        assertSame(ruta, gestor.buscarRuta(ruta.getUuid()));
    }

    @Test
    void buscarRuta_inexistente_lanzaRutaNotFound() {
        UUID uuid = UUID.randomUUID();
        when(rutaRepository.findById(uuid)).thenReturn(Optional.empty());

        assertThrows(RutaNotFoundException.class, () -> gestor.buscarRuta(uuid));
    }

    @Test
    void getMapa_armaElLinkDeGoogleMapsConLasDireccionesDeLasParadas() {
        Ruta ruta = new Ruta(new ArrayList<>(List.of(
                new Parada(new ArrayList<>(), deposito, null),
                new Parada(new ArrayList<>(), dirA, null),
                new Parada(new ArrayList<>(), deposito, null))), camion, LocalDate.now());
        when(rutaRepository.findById(ruta.getUuid())).thenReturn(Optional.of(ruta));

        String mapa = gestor.getMapa(ruta.getUuid());

        assertEquals("https://www.google.com/maps/dir/Mercedes+1951/Av.+Medrano+951/Mercedes+1951", mapa);
    }

    // ================================================================ registrarInicioDeRuta

    @Test
    void registrarInicioDeRuta_conRutaInexistente_lanzaRutaNotFound() {
        UUID uuid = UUID.randomUUID();
        when(rutaRepository.findById(uuid)).thenReturn(Optional.empty());

        assertThrows(RutaNotFoundException.class, () -> gestor.registrarInicioDeRuta(uuid));

        verify(notificacionesRepository, never()).save(any());
    }

    @Test
    void registrarInicioDeRuta_ponenEnTrasladoLasEntregasYGuardaLaNotificacionDeInicio() {
        DonacionIndependiente d1 = new DonacionIndependiente(UUID.randomUUID(), 10f, 1f, UUID.randomUUID(), UUID.randomUUID(), "Entidad A", dirA, deposito);
        DonacionIndependiente d2 = new DonacionIndependiente(UUID.randomUUID(), 5f, 1f, UUID.randomUUID(), UUID.randomUUID(), "Entidad A", dirA, deposito);
        Entrega entrega = new Entrega(new ArrayList<>(List.of(d1, d2)), "Entidad A", UUID.randomUUID(), UUID.randomUUID(), dirA, deposito, 15f, 2f);
        Ruta ruta = rutaConUnaEntrega(entrega);
        when(rutaRepository.findById(ruta.getUuid())).thenReturn(Optional.of(ruta));
        RutaDTO rutaDTO = new RutaDTO(ruta.getUuid(), new ArrayList<>(), camion, LocalDate.now());
        when(mapper.toDTO(ruta)).thenReturn(rutaDTO);

        RutaDTO resultado = gestor.registrarInicioDeRuta(ruta.getUuid());

        assertSame(rutaDTO, resultado);
        entrega.setEstadoEntrega(Estado.EN_TRASLADO);

        ArgumentCaptor<Notificacion> captor = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificacionesRepository).save(captor.capture());
        Notificacion n = captor.getValue();
        assertEquals(TipoNotificacion.INICIO_RUTA, n.getTipoNotificacion());
        assertEquals(List.of(d1.getUuid(), d2.getUuid()), n.getDonacionesIndependientes());
        assertEquals(List.of("Entidad A"), n.getEntidadBeneficiaria());
        assertEquals("AAA111", n.getCamion());
        assertEquals("https://www.google.com/maps/dir/Mercedes+1951/Av.+Medrano+951", n.getMapa());
        assertNull(n.getJustificacion());
    }

    @Test
    void registrarInicioDeRuta_ignoraLasParadasSinEntregasAlListarLasEntidades() {
        // Paradas del depósito (sin entregas) no deben figurar como entidad beneficiaria
        Entrega entrega = new Entrega(new ArrayList<>(), "Entidad A", UUID.randomUUID(), UUID.randomUUID(), dirA, deposito, 1f, 1f);
        Ruta ruta = new Ruta(new ArrayList<>(List.of(
                new Parada(new ArrayList<>(), deposito, null),
                new Parada(new ArrayList<>(List.of(entrega)), dirA, null),
                new Parada(new ArrayList<>(), deposito, null))), camion, LocalDate.now());
        when(rutaRepository.findById(ruta.getUuid())).thenReturn(Optional.of(ruta));
        when(mapper.toDTO(ruta)).thenReturn(new RutaDTO(ruta.getUuid(), new ArrayList<>(), camion, LocalDate.now()));

        gestor.registrarInicioDeRuta(ruta.getUuid());

        ArgumentCaptor<Notificacion> captor = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificacionesRepository).save(captor.capture());
        assertEquals(List.of("Entidad A"), captor.getValue().getEntidadBeneficiaria());
    }

    // ================================================================ leerNotificaciones

    @Test
    void leerNotificaciones_devuelveTodasYLasBorraDelRepositorio() {
        Notificacion n = new Notificacion(TipoNotificacion.INICIO_RUTA, new ArrayList<>(), new ArrayList<>(),
                "mapa", "AAA111", null, null, null);
        when(notificacionesRepository.findAll()).thenReturn(List.of(n));

        ArrayList<Notificacion> leidas = gestor.leerNotificaciones();

        assertEquals(List.of(n), leidas);
        InOrder orden = inOrder(notificacionesRepository);
        orden.verify(notificacionesRepository).findAll();
        orden.verify(notificacionesRepository).deleteAll(List.of(n));
    }
}
