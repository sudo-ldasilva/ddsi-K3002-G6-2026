package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ddsi.logistica.service.ArmadorDeEntregas;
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
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.dto.ParadaDTO;
import com.ddsi.logistica.errors.EntregaNotFoundException;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.EntregaRepository;
import com.ddsi.logistica.repository.NotificacionesRepository;

@ExtendWith(MockitoExtension.class)
class GestorEntregaTest {

    @Mock private GestorRuta gestorRuta;
    @Mock private GestorCamion gestorCamion;
    @Mock private EntregaRepository entregaRepository;
    @Mock private NotificacionesRepository notificacionesRepository;
    @Mock private Mapper mapper;

    private GestorEntrega gestor;
    private ArmadorDeEntregas armadorDeEntregas;

    private Direccion deposito;
    private Direccion dirA;
    private Direccion dirB;

    @BeforeEach
    void setUp() {
        gestor = new GestorEntrega(gestorRuta, entregaRepository, notificacionesRepository, mapper);
        armadorDeEntregas = new ArmadorDeEntregas(gestorCamion, entregaRepository);
        deposito = new Direccion(UUID.randomUUID(), "Mercedes 1951", "CABA", "Argentina");
        dirA = new Direccion(UUID.randomUUID(), "Av. Medrano 951", "CABA", "Argentina");
        dirB = new Direccion(UUID.randomUUID(), "Dr. Guillermo Rawson 783", "Buenos Aires", "Argentina");
    }

    private DonacionIndependiente donacion(String entidad, Direccion destino, float peso, float volumen) {
        return new DonacionIndependiente(UUID.randomUUID(), peso, volumen, UUID.randomUUID(), UUID.randomUUID(), entidad, destino, deposito);
    }

    // ================================================================ armarEntregas

    @Test
    void armarEntregas_agrupaLasDonacionesPorDireccionDeLaEntidadYSumaPesoYVolumen() {
        DonacionIndependiente d1 = donacion("Entidad A", dirA, 10, 1);
        DonacionIndependiente d2 = donacion("Entidad A", dirA, 5, 2);
        DonacionIndependiente d3 = donacion("Entidad B", dirB, 7, 3);
        when(gestorCamion.entraEnAlgunCamion(anyDouble(), anyDouble())).thenReturn(true);

        ArrayList<Entrega> entregas = armadorDeEntregas.armarEntregas(new ArrayList<>(List.of(d1, d2, d3)));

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
        ArrayList<Entrega> entregas = armadorDeEntregas.armarEntregas(new ArrayList<>());

        assertEquals(0, entregas.size());
    }

    @Test
    void armarEntregas_siLasDonacionesNoEntranJuntasEnUnCamion_lasPartesEnVariasEntregas() {
        List<DonacionIndependiente> donaciones = new ArrayList<>();
        for (int i = 0; i < 4; i++) donaciones.add(donacion("Entidad A", dirA, 100, 1));
        // El camión más grande carga hasta 250 kg
        when(gestorCamion.entraEnAlgunCamion(anyDouble(), anyDouble()))
                .thenAnswer(inv -> (double) inv.getArgument(0) <= 250);

        ArrayList<Entrega> entregas = armadorDeEntregas.armarEntregas(new ArrayList<>(donaciones));

        assertEquals(2, entregas.size());
        assertEquals(200f, entregas.get(0).getPeso());
        assertEquals(200f, entregas.get(1).getPeso());
        assertEquals(4, entregas.stream().mapToInt(e -> e.getDonaciones().size()).sum(), "no se pierde ninguna donación");
        verify(entregaRepository).saveAll(entregas);
    }

    // ================================================================ consultas y cambios simples

    @Test
    void obtenerEntregasPendientes_pideAlRepositorioLasEnEstadoPendiente() {
        ArrayList<Entrega> pendientes = new ArrayList<>();
        when(entregaRepository.findAllByEstadoAndParadaIsNull(Estado.PENDIENTE)).thenReturn(pendientes);

        assertSame(pendientes, gestor.obtenerEntregasPendientes());
    }

    @Test
    void actualizarEntrega_laGuarda() {
        Entrega entrega = new Entrega(new ArrayList<>(), "Entidad A", UUID.randomUUID(), UUID.randomUUID(), dirA, deposito, 1f, 1f);

        gestor.actualizarEntrega(entrega);

        verify(entregaRepository).save(entrega);
    }

    @Test
    void registrarEntregaExitosa_reenviaLasFotosEnLaNotificacionSinGuardarlasEnLaEntrega() {
        DonacionIndependiente d1 = donacion("Entidad A", dirA, 10, 1);
        Entrega entrega = new Entrega(new ArrayList<>(List.of(d1)), "Entidad A", UUID.randomUUID(), UUID.randomUUID(), dirA, deposito, 10f, 1f);
        Parada parada = new Parada(new ArrayList<>(List.of(entrega)), dirA, null);
        Ruta ruta = new Ruta(new ArrayList<>(List.of(parada)), new Camion("AAA111", 20f, 1000f, 3f, true), LocalDate.now());
        parada.setRuta(ruta);
        parada.registrarVisita(java.time.LocalDateTime.now());
        entrega.setParada(parada);
        entrega.setEstadoEntrega(Estado.EN_TRASLADO);

        when(entregaRepository.findById(entrega.getUuid())).thenReturn(Optional.of(entrega));
        when(entregaRepository.save(entrega)).thenReturn(entrega);
        when(mapper.toDTO(entrega)).thenReturn(dtoDe(entrega, null));
        when(gestorRuta.getMapa(ruta.getUuid())).thenReturn("https://mapa");
        when(gestorRuta.buscarRuta(ruta.getUuid())).thenReturn(ruta);

        gestor.registrarEntregaExitosa(entrega.getUuid(), List.of("https://foto-1", " ", " https://foto-2 "));

        ArgumentCaptor<Notificacion> captor = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificacionesRepository).save(captor.capture());
        Notificacion n = captor.getValue();
        assertEquals(TipoNotificacion.ENTREGA_EXITOSA, n.getTipoNotificacion());
        assertEquals(List.of("https://foto-1", "https://foto-2"), n.getFotos());
        assertNull(n.getJustificacion());
    }

    @Test
    void buscarEntrega_inexistente_lanzaEntregaNotFound() {
        UUID uuid = UUID.randomUUID();
        when(entregaRepository.findById(uuid)).thenReturn(Optional.empty());

        assertThrows(EntregaNotFoundException.class, () -> gestor.buscarEntrega(uuid));
    }

    // ================================================================ notificaciones de entrega

    private EntregaDTO dtoDe(Entrega entrega, ParadaDTO parada) {
        return new EntregaDTO(entrega.getUuid(), entrega.getDonaciones(), entrega.getRazonSocial(), entrega.getUuidEntidad(), entrega.getUuidDonante(), dirA.getUuid(), deposito.getUuid(),
                entrega.getPeso(), entrega.getVolumen(), entrega.getEstado(), parada);
    }

    @Test
    void registrarEntregaExitosa_marcaLaEntregaComoEntregadaYGuardaUnaNotificacionDeEntregaExitosa() {
        DonacionIndependiente d1 = donacion("Entidad A", dirA, 10, 1);
        Entrega entrega = new Entrega(new ArrayList<>(List.of(d1)), "Entidad A", UUID.randomUUID(), UUID.randomUUID(), dirA, deposito, 10f, 1f);
        Parada parada = new Parada(new ArrayList<>(List.of(entrega)), dirA, null);
        Ruta ruta = new Ruta(new ArrayList<>(List.of(parada)), new Camion("AAA111", 20f, 1000f, 3f, true), LocalDate.now());
        parada.setRuta(ruta);
        parada.registrarVisita(java.time.LocalDateTime.now());   // el camión ya llegó a la entidad
        entrega.setParada(parada);
        entrega.setEstadoEntrega(Estado.EN_TRASLADO);   // simula que la ruta ya inició
        EntregaDTO dto = dtoDe(entrega, null);

        when(entregaRepository.findById(entrega.getUuid())).thenReturn(Optional.of(entrega));
        when(entregaRepository.save(entrega)).thenReturn(entrega);
        when(mapper.toDTO(entrega)).thenReturn(dto);
        when(gestorRuta.getMapa(ruta.getUuid())).thenReturn("https://mapa");
        when(gestorRuta.buscarRuta(ruta.getUuid())).thenReturn(ruta);

        EntregaDTO resultado = gestor.registrarEntregaExitosa(entrega.getUuid());

        assertSame(dto, resultado);
        assertEquals(Estado.ENTREGADA, entrega.getEstado());
        ArgumentCaptor<Notificacion> captor = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificacionesRepository).save(captor.capture());
        Notificacion n = captor.getValue();
        assertEquals(TipoNotificacion.ENTREGA_EXITOSA, n.getTipoNotificacion());
        assertEquals(List.of(d1.getUuid()), n.getDonacionesIndependientes());
        assertEquals(List.of("Entidad A"), n.getEntidadBeneficiaria());
        assertEquals("https://mapa", n.getMapa());
        assertEquals("AAA111", n.getCamion());
        assertNull(n.getJustificacion());
    }

    @Test
    void registrarEntregaFallida_marcaLaEntregaComoNoRecibidaYGuardaLaJustificacion() {
        DonacionIndependiente d1 = donacion("Entidad A", dirA, 10, 1);
        Entrega entrega = new Entrega(new ArrayList<>(List.of(d1)), "Entidad A", UUID.randomUUID(), UUID.randomUUID(), dirA, deposito, 10f, 1f);
        UUID uuidRuta = UUID.randomUUID();
        Parada parada = new Parada(List.of(entrega), dirA, null);
        EntregaDTO dto = dtoDe(entrega, mapper.toDTO(parada));
        Ruta ruta = new Ruta(List.of(parada), new Camion("AAA111", 20f, 1000f, 3f, true), LocalDate.now());
        parada.setRuta(ruta);
        entrega.setParada(parada);
        entrega.setEstadoEntrega(Estado.EN_TRASLADO);

        when(entregaRepository.findById(entrega.getUuid())).thenReturn(Optional.of(entrega));
        when(entregaRepository.save(entrega)).thenReturn(entrega);
        when(mapper.toDTO(entrega)).thenReturn(dto);
        when(gestorRuta.getMapa(ruta.getUuid())).thenReturn("https://mapa/");
        when(gestorRuta.buscarRuta(ruta.getUuid())).thenReturn(ruta);

        gestorRuta.registrarInicioDeRuta(uuidRuta);
        gestor.registrarEntregaFallida(entrega.getUuid(), "vencida");

        assertEquals(Estado.NO_RECIBIDA, entrega.getEstado());
        ArgumentCaptor<Notificacion> captor = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificacionesRepository).save(captor.capture());
        assertEquals(TipoNotificacion.ENTREGA_FALLIDA, captor.getValue().getTipoNotificacion());
        assertEquals("vencida", captor.getValue().getJustificacion());
        assertEquals("AAA111", captor.getValue().getCamion());
    }
}
