package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ddsi.logistica.service.GestorCamion;
import com.ddsi.logistica.service.GestorEntrega;
import com.ddsi.logistica.service.GestorRuta;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.DonacionIndependiente;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Notificacion.Notificacion;
import com.ddsi.logistica.domain.Notificacion.TipoNotificacion;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.dto.ParadaDTO;
import com.ddsi.logistica.errors.EntregaNotFoundException;
import com.ddsi.logistica.errors.NoHayCamionesQuePuedanLlevarLasDonaciones;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.EntregaRepository;
import com.ddsi.logistica.repository.NotificacionesRepository;

/** Tests unitarios de GestorEntrega con repositorios, mapper y gestores colaboradores mockeados. */
@ExtendWith(MockitoExtension.class)
class GestorEntregaTest {

    @Mock private GestorRuta gestorRuta;
    @Mock private GestorCamion gestorCamion;
    @Mock private EntregaRepository entregaRepository;
    @Mock private NotificacionesRepository notificacionesRepository;
    @Mock private Mapper mapper;

    private GestorEntrega gestor;

    private Direccion deposito;
    private Direccion dirA;
    private Direccion dirB;

    @BeforeEach
    void setUp() {
        gestor = new GestorEntrega(gestorRuta, gestorCamion, entregaRepository, notificacionesRepository, mapper);
        deposito = new Direccion(UUID.randomUUID(), "Mercedes 1951", "CABA", "Argentina");
        dirA = new Direccion(UUID.randomUUID(), "Av. Medrano 951", "CABA", "Argentina");
        dirB = new Direccion(UUID.randomUUID(), "Dr. Guillermo Rawson 783", "Buenos Aires", "Argentina");
    }

    private DonacionIndependiente donacion(String entidad, Direccion destino, float peso, float volumen) {
        return new DonacionIndependiente(UUID.randomUUID(), peso, volumen, UUID.randomUUID(), entidad, destino, deposito);
    }

    // ================================================================ armarEntregas

    @Test
    void armarEntregas_agrupaLasDonacionesPorDireccionDeLaEntidadYSumaPesoYVolumen() {
        DonacionIndependiente d1 = donacion("Entidad A", dirA, 10, 1);
        DonacionIndependiente d2 = donacion("Entidad A", dirA, 5, 2);
        DonacionIndependiente d3 = donacion("Entidad B", dirB, 7, 3);
        when(gestorCamion.entraEnAlgunCamion(anyDouble(), anyDouble())).thenReturn(true);

        ArrayList<Entrega> entregas = gestor.armarEntregas(new ArrayList<>(List.of(d1, d2, d3)));

        assertEquals(2, entregas.size());
        Entrega aEntidadA = entregas.stream().filter(e -> e.getDireccionEntidad() == dirA).findFirst().orElseThrow();
        Entrega aEntidadB = entregas.stream().filter(e -> e.getDireccionEntidad() == dirB).findFirst().orElseThrow();
        assertEquals(List.of(d1, d2), aEntidadA.getDonaciones());
        assertEquals(15f, aEntidadA.getPeso());
        assertEquals(3f, aEntidadA.getVolumen());
        assertEquals("Entidad A", aEntidadA.getRazonSocial());
        assertEquals(List.of(d3), aEntidadB.getDonaciones());
        assertSame(deposito, aEntidadA.getDireccionDeposito());
        assertEquals(Estado.PENDIENTE, aEntidadA.getEstado());
        verify(entregaRepository).saveAll(entregas);
    }

    @Test
    void armarEntregas_sinDonaciones_noGeneraEntregas() {
        ArrayList<Entrega> entregas = gestor.armarEntregas(new ArrayList<>());

        assertEquals(0, entregas.size());
    }

    @Test
    void armarEntregas_siLasDonacionesNoEntranJuntasEnUnCamion_lasPartesEnVariasEntregas() {
        List<DonacionIndependiente> donaciones = new ArrayList<>();
        for (int i = 0; i < 4; i++) donaciones.add(donacion("Entidad A", dirA, 100, 1));
        // El camión más grande carga hasta 250 kg
        when(gestorCamion.entraEnAlgunCamion(anyDouble(), anyDouble()))
                .thenAnswer(inv -> (double) inv.getArgument(0) <= 250);

        ArrayList<Entrega> entregas = gestor.armarEntregas(new ArrayList<>(donaciones));

        assertEquals(2, entregas.size());
        assertEquals(200f, entregas.get(0).getPeso());
        assertEquals(200f, entregas.get(1).getPeso());
        assertEquals(4, entregas.stream().mapToInt(e -> e.getDonaciones().size()).sum(), "no se pierde ninguna donación");
        verify(entregaRepository).saveAll(entregas);
    }

    @Test
    void armarEntregas_siUnaDonacionNoEntraEnNingunCamion_lanzaExcepcionYNoGuardaNada() {
        when(gestorCamion.entraEnAlgunCamion(anyDouble(), anyDouble())).thenReturn(false);
        ArrayList<DonacionIndependiente> donaciones = new ArrayList<>(List.of(donacion("Entidad A", dirA, 9999, 1)));

        assertThrows(NoHayCamionesQuePuedanLlevarLasDonaciones.class, () -> gestor.armarEntregas(donaciones));

        verify(entregaRepository, never()).saveAll(any());
    }

    // ================================================================ consultas y cambios simples

    @Test
    void obtenerEntregasPendientes_pideAlRepositorioLasEnEstadoPendiente() {
        ArrayList<Entrega> pendientes = new ArrayList<>();
        when(entregaRepository.findAllByEstado(Estado.PENDIENTE)).thenReturn(pendientes);

        assertSame(pendientes, gestor.obtenerEntregasPendientes());
    }

    @Test
    void actualizarEntrega_laGuarda() {
        Entrega entrega = new Entrega(new ArrayList<>(), "Entidad A", dirA, deposito, 1f, 1f);

        gestor.actualizarEntrega(entrega);

        verify(entregaRepository).save(entrega);
    }

    @Test
    void cambiarEstado_actualizaElEstadoYGuarda() {
        Entrega entrega = new Entrega(new ArrayList<>(), "Entidad A", dirA, deposito, 1f, 1f);
        EntregaDTO dto = dtoDe(entrega, null);
        when(entregaRepository.findById(entrega.getUUID())).thenReturn(Optional.of(entrega));
        when(entregaRepository.save(entrega)).thenReturn(entrega);
        when(mapper.toDTO(entrega)).thenReturn(dto);

        EntregaDTO resultado = gestor.cambiarEstado(entrega.getUUID(), Estado.EN_TRASLADO);

        assertSame(dto, resultado);
        assertEquals(Estado.EN_TRASLADO, entrega.getEstado());
    }

    @Test
    void cambiarEstado_deEntregaInexistente_lanzaEntregaNotFound() {
        UUID uuid = UUID.randomUUID();
        when(entregaRepository.findById(uuid)).thenReturn(Optional.empty());

        assertThrows(EntregaNotFoundException.class, () -> gestor.cambiarEstado(uuid, Estado.ENTREGADA));

        verify(entregaRepository, never()).save(any());
    }

    @Test
    void agregarConfirmacionEntrega_guardaLaFotoDeConfirmacion() {
        Entrega entrega = new Entrega(new ArrayList<>(), "Entidad A", dirA, deposito, 1f, 1f);
        when(entregaRepository.findById(entrega.getUUID())).thenReturn(Optional.of(entrega));
        when(entregaRepository.save(entrega)).thenReturn(entrega);

        gestor.agregarConfirmacionEntrega(entrega.getUUID(), "foto-base64");

        assertEquals("foto-base64", entrega.getFotoConfirmacion());
        verify(entregaRepository).save(entrega);
    }

    @Test
    void buscarEntrega_inexistente_lanzaEntregaNotFound() {
        UUID uuid = UUID.randomUUID();
        when(entregaRepository.findById(uuid)).thenReturn(Optional.empty());

        assertThrows(EntregaNotFoundException.class, () -> gestor.buscarEntrega(uuid));
    }

    // ================================================================ notificaciones de entrega

    private EntregaDTO dtoDe(Entrega entrega, ParadaDTO parada) {
        return new EntregaDTO(entrega.getDonaciones(), entrega.getRazonSocial(), dirA.getUuid(), deposito.getUuid(),
                entrega.getPeso(), entrega.getVolumen(), entrega.getEstado(), parada);
    }

    @Test
    void registrarEntregaExitosa_marcaLaEntregaComoEntregadaYGuardaUnaNotificacionDeEntregaExitosa() {
        DonacionIndependiente d1 = donacion("Entidad A", dirA, 10, 1);
        Entrega entrega = new Entrega(new ArrayList<>(List.of(d1)), "Entidad A", dirA, deposito, 10f, 1f);
        UUID uuidRuta = UUID.randomUUID();
        ParadaDTO parada = new ParadaDTO(UUID.randomUUID(), new ArrayList<>(), dirA.getUuid(), false, uuidRuta);
        EntregaDTO dto = dtoDe(entrega, parada);
        Ruta ruta = new Ruta(new ArrayList<>(), new Camion("AAA111", 20f, 1000f, 3f, true));

        when(entregaRepository.findById(entrega.getUUID())).thenReturn(Optional.of(entrega));
        when(entregaRepository.save(entrega)).thenReturn(entrega);
        when(mapper.toDTO(entrega)).thenReturn(dto);
        when(gestorRuta.getMapa(uuidRuta)).thenReturn("https://mapa");
        when(gestorRuta.buscarRuta(uuidRuta)).thenReturn(ruta);

        EntregaDTO resultado = gestor.registrarEntregaExitosa(entrega.getUUID());

        assertSame(dto, resultado);
        assertEquals(Estado.ENTREGADA, entrega.getEstado());
        ArgumentCaptor<Notificacion> captor = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificacionesRepository).save(captor.capture());
        Notificacion n = captor.getValue();
        assertEquals(TipoNotificacion.ENTREGA_EXITOSA, n.getTipoNotificacion());
        assertEquals(List.of(d1.getUUID()), n.getDonacionesIndependientes());
        assertEquals(List.of("Entidad A"), n.getEntidadBeneficiaria());
        assertEquals("https://mapa", n.getMapa());
        assertEquals("AAA111", n.getCamion());
        assertNull(n.getJustificacion());
    }

    @Test
    void registrarEntregaFallida_marcaLaEntregaComoNoRecibidaYGuardaLaJustificacion() {
        DonacionIndependiente d1 = donacion("Entidad A", dirA, 10, 1);
        Entrega entrega = new Entrega(new ArrayList<>(List.of(d1)), "Entidad A", dirA, deposito, 10f, 1f);
        UUID uuidRuta = UUID.randomUUID();
        ParadaDTO parada = new ParadaDTO(UUID.randomUUID(), new ArrayList<>(), dirA.getUuid(), false, uuidRuta);
        EntregaDTO dto = dtoDe(entrega, parada);
        Ruta ruta = new Ruta(new ArrayList<>(), new Camion("AAA111", 20f, 1000f, 3f, true));

        when(entregaRepository.findById(entrega.getUUID())).thenReturn(Optional.of(entrega));
        when(entregaRepository.save(entrega)).thenReturn(entrega);
        when(mapper.toDTO(entrega)).thenReturn(dto);
        when(gestorRuta.getMapa(uuidRuta)).thenReturn("https://mapa");
        when(gestorRuta.buscarRuta(uuidRuta)).thenReturn(ruta);

        gestor.registrarEntregaFallida(entrega.getUUID(), "vencida");

        assertEquals(Estado.NO_RECIBIDA, entrega.getEstado());
        ArgumentCaptor<Notificacion> captor = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificacionesRepository).save(captor.capture());
        assertEquals(TipoNotificacion.ENTREGA_FALLIDA, captor.getValue().getTipoNotificacion());
        assertEquals("vencida", captor.getValue().getJustificacion());
        assertEquals("AAA111", captor.getValue().getCamion());
    }
}
