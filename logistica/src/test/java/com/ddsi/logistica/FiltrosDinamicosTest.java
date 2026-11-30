package com.ddsi.logistica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Entregas.Estado;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.dto.CamionDTO;
import com.ddsi.logistica.dto.EntregaDTO;
import com.ddsi.logistica.dto.RutaDTO;
import com.ddsi.logistica.errors.FiltroInvalidoException;
import com.ddsi.logistica.graphql.input.RutaFiltro;
import com.ddsi.logistica.mapper.Mapper;
import com.ddsi.logistica.repository.*;
import com.ddsi.logistica.service.*;

/** Tests unitarios de los filtros dinámicos (repositorios mockeados, sin MongoDB). */
class FiltrosDinamicosTest {

    private final Mapper mapper = new Mapper();
    private CamionRepository camionRepository;
    private EntregaRepository entregaRepository;
    private RutaRepository rutaRepository;

    private GestorCamion gestorCamion;
    private GestorEntrega gestorEntrega;
    private GestorRuta gestorRuta;

    @BeforeEach
    void setUp() {
        camionRepository = mock(CamionRepository.class);
        entregaRepository = mock(EntregaRepository.class);
        rutaRepository = mock(RutaRepository.class);

        gestorCamion = new GestorCamion(camionRepository, mapper);
        gestorEntrega = new GestorEntrega(null, entregaRepository, mock(NotificacionesRepository.class), mapper);
        gestorRuta = new GestorRuta(
                gestorCamion, gestorEntrega, mock(GestorDireccion.class),
                mock(DonacionIndependienteRepository.class), mock(NotificacionesRepository.class),
                rutaRepository, mapper, mock(ArmadorDeEntregas.class), mock(ArmadorDeRuta.class), entregaRepository);
    }

    // ---------- camiones ----------

    private List<Camion> flota() {
        Camion chico = new Camion("AAA111", 10f, 500f, 2.5f, true);
        Camion grande = new Camion("BBB222", 40f, 3000f, 3.8f, true);
        Camion ocupado = new Camion("CCC333", 40f, 3000f, 3.8f, false);
        Camion baja = new Camion("DDD444", 40f, 3000f, 3.8f, true);
        baja.setActivo(false);
        return List.of(chico, grande, ocupado, baja);
    }

    private List<String> patentes(List<CamionDTO> camiones) {
        return camiones.stream().map(CamionDTO::getPatente).toList();
    }

    @Test
    void camiones_sinFiltros_excluyeLosDadosDeBaja() {
        when(camionRepository.findAll()).thenReturn(flota());

        assertEquals(List.of("AAA111", "BBB222", "CCC333"),
                patentes(gestorCamion.buscarCamiones(null, null, null, null, false)));
    }

    @Test
    void camiones_incluirInactivos_losDevuelveTambien() {
        when(camionRepository.findAll()).thenReturn(flota());

        assertTrue(patentes(gestorCamion.buscarCamiones(null, null, null, null, true)).contains("DDD444"));
    }

    @Test
    void camiones_combinaFiltros() {
        when(camionRepository.findAll()).thenReturn(flota());

        // disponibles, carga >= 1000 y altura <= 4  -> sólo BBB222
        assertEquals(List.of("BBB222"),
                patentes(gestorCamion.buscarCamiones(true, 1000.0, null, 4.0, false)));
        // altura máxima 3 -> sólo el chico
        assertEquals(List.of("AAA111"),
                patentes(gestorCamion.buscarCamiones(null, null, null, 3.0, false)));
        // volumen mínimo 20, no disponibles -> CCC333
        assertEquals(List.of("CCC333"),
                patentes(gestorCamion.buscarCamiones(false, null, 20.0, null, false)));
    }

    // ---------- entregas ----------

    private Entrega entrega(String razonSocial, Estado estado, Camion camion) {
        Direccion dir = new Direccion(UUID.randomUUID(), "Calle 1", "CABA", "AR");
        Entrega e = new Entrega(new ArrayList<>(), razonSocial, UUID.randomUUID(), UUID.randomUUID(), dir, dir, 10f, 1f);
        e.setEstadoEntrega(estado);
        if (camion != null) {
            Ruta ruta = new Ruta(new ArrayList<>(), camion, LocalDate.now());
            e.setParada(new Parada(new ArrayList<>(), dir, ruta));
        }
        return e;
    }

    @Test
    void entregas_filtraPorEstadoDelegandoEnElRepositorio() {
        Entrega enTraslado = entrega("Comedor Sol", Estado.EN_TRASLADO, null);
        when(entregaRepository.findByEstado(Estado.EN_TRASLADO)).thenReturn(List.of(enTraslado));

        List<EntregaDTO> resultado = gestorEntrega.buscarEntregas(Estado.EN_TRASLADO, null, null);

        assertEquals(1, resultado.size());
        assertEquals(enTraslado.getUUID(), resultado.getFirst().getUUID());
    }

    @Test
    void entregas_razonSocialContieneSinDistinguirMayusculas() {
        Entrega sol = entrega("Comedor Sol", Estado.PENDIENTE, null);
        Entrega luna = entrega("Escuela Luna", Estado.PENDIENTE, null);
        when(entregaRepository.findAll()).thenReturn(List.of(sol, luna));

        List<EntregaDTO> resultado = gestorEntrega.buscarEntregas(null, "comedor", null);

        assertEquals(List.of(sol.getUUID()), resultado.stream().map(EntregaDTO::getUUID).toList());
    }

    @Test
    void entregas_filtraPorPatenteDelCamionYDescartaLasSinRuta() {
        Camion c1 = new Camion("AAA111", 10f, 500f, 2.5f, true);
        Camion c2 = new Camion("BBB222", 10f, 500f, 2.5f, true);
        Entrega deC1 = entrega("Uno", Estado.EN_TRASLADO, c1);
        Entrega deC2 = entrega("Dos", Estado.EN_TRASLADO, c2);
        Entrega sinRuta = entrega("Tres", Estado.PENDIENTE, null);
        when(entregaRepository.findAll()).thenReturn(List.of(deC1, deC2, sinRuta));

        List<EntregaDTO> resultado = gestorEntrega.buscarEntregas(null, null, "aaa111");

        assertEquals(List.of(deC1.getUUID()), resultado.stream().map(EntregaDTO::getUUID).toList());
    }

    // ---------- rutas ----------

    private Ruta ruta(String patente, LocalDate fecha) {
        return new Ruta(new ArrayList<>(), new Camion(patente, 10f, 500f, 2.5f, true), fecha);
    }

    @Test
    void rutas_filtraPorRangoInclusivoYPatenteYOrdenaPorFechaDescendente() {
        Ruta r1 = ruta("AAA111", LocalDate.of(2026, 11, 1));
        Ruta r2 = ruta("AAA111", LocalDate.of(2026, 11, 10));
        Ruta r3 = ruta("BBB222", LocalDate.of(2026, 11, 10));
        Ruta r4 = ruta("AAA111", LocalDate.of(2026, 12, 1));
        when(rutaRepository.findAll()).thenReturn(List.of(r1, r2, r3, r4));

        List<RutaDTO> rango = gestorRuta.buscarRutas(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 10), null);
        assertEquals(3, rango.size());
        assertEquals(r1.getUUID(), rango.getLast().getUUID()); // la más vieja al final

        List<RutaDTO> conPatente = gestorRuta.buscarRutas(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 10), "AAA111");
        assertEquals(List.of(r2.getUUID(), r1.getUUID()), conPatente.stream().map(RutaDTO::getUUID).toList());
    }

    @Test
    void rutas_rangoInvertido_lanzaFiltroInvalido() {
        assertThrows(FiltroInvalidoException.class,
                () -> gestorRuta.buscarRutas(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 1), null));
    }

    // ---------- RutaFiltro (parseo de fechas) ----------

    @Test
    void rutaFiltro_fechaExactaSeConvierteEnRangoDeUnDia() {
        RutaFiltro filtro = new RutaFiltro("2026-11-29", null, null, null);

        assertEquals(LocalDate.of(2026, 11, 29), filtro.desde());
        assertEquals(LocalDate.of(2026, 11, 29), filtro.hasta());
    }

    @Test
    void rutaFiltro_sinFechas_noFiltra() {
        RutaFiltro filtro = new RutaFiltro(null, null, null, "AAA111");

        assertNull(filtro.desde());
        assertNull(filtro.hasta());
    }

    @Test
    void rutaFiltro_fechaMalFormateadaOCombinadaConRango_lanzaFiltroInvalido() {
        assertThrows(FiltroInvalidoException.class, () -> new RutaFiltro(null, "29/11/2026", null, null).desde());
        assertThrows(FiltroInvalidoException.class, () -> new RutaFiltro("2026-11-29", "2026-11-01", null, null).desde());
    }
}
