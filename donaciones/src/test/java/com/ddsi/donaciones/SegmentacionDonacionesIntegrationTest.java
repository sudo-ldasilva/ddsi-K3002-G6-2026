package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.ddsi.donaciones.domain.Donacion.Bien;
import com.ddsi.donaciones.domain.Donacion.BienDonado;
import com.ddsi.donaciones.domain.Donacion.BienDonadoPerecedero;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.dto.DonacionesPorUUIDDTO;
import com.ddsi.donaciones.errors.ErrorConexionConIncentivosException;

/**
 * CASO DE USO: "Segmentación de donaciones"
 *
 * Un donante carga una Donacion con varios bienes. El scheduler nocturno la parte en
 * DonacionesIndependientes (una por subcategoría; los perecederos además se separan por
 * fecha de vencimiento), descarta lo vencido, persiste todo y avisa a Incentivos.
 *
 * Integran: GestorDonaciones + dominio + Mapper (reales)  |  Mocks: repositorios e IncentivosService.
 */
class SegmentacionDonacionesIntegrationTest {

    private ContextoDonaciones ctx;
    private PersonaHumana donante;
    private Bien bienMesa;
    private Bien bienSilla;
    private Bien bienTomate;

    @BeforeEach
    void setUp() {
        ctx = new ContextoDonaciones();
        donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");

        Subcategoria mesa = Fixtures.subcategoria(1, "Mesa", false, false);
        Subcategoria silla = Fixtures.subcategoria(2, "Silla", false, false);
        Subcategoria tomate = Fixtures.subcategoria(3, "Tomate", true, false);
        bienMesa = Fixtures.bien(10, mesa);
        bienSilla = Fixtures.bien(11, silla);
        bienTomate = Fixtures.bien(12, tomate);
    }

    // ------------------------------------------------------------------ agrupación

    @Test
    @DisplayName("Bienes de la misma subcategoría se agrupan en UNA donación independiente")
    void mismaSubcategoriaSeAgrupa() {
        Donacion donacion = Fixtures.donacion(donante,
                new BienDonado(2, bienMesa), new BienDonado(3, bienMesa));

        List<DonacionIndependiente> resultado = ctx.gestor.generarDonacionesIndependientes(donacion);

        assertEquals(1, resultado.size());
        assertEquals(2, resultado.get(0).getBienes().size());
        assertEquals(List.of(EstadoDeDonacion.EN_DEPOSITO), Fixtures.historial(resultado.get(0)));
        assertTrue(donacion.getFueSegmentada(), "La donación original debe quedar marcada como segmentada");
        verify(ctx.donacionIndependienteRepository).save(resultado.get(0));
        verify(ctx.donacionRepository).save(donacion);
    }

    @Test
    @DisplayName("Subcategorías distintas generan donaciones independientes distintas")
    void subcategoriasDistintasSeSeparan() {
        Donacion donacion = Fixtures.donacion(donante,
                new BienDonado(2, bienMesa), new BienDonado(4, bienSilla));

        List<DonacionIndependiente> resultado = ctx.gestor.generarDonacionesIndependientes(donacion);

        assertEquals(2, resultado.size());
        verify(ctx.donacionIndependienteRepository, times(2)).save(any(DonacionIndependiente.class));
    }

    @Test
    @DisplayName("Perecederos con la MISMA fecha de vencimiento se agrupan")
    void perecederosMismoVencimientoSeAgrupan() {
        LocalDate vence = LocalDate.now().plusDays(5);
        Donacion donacion = Fixtures.donacion(donante,
                new BienDonadoPerecedero(1, bienTomate, vence),
                new BienDonadoPerecedero(2, bienTomate, vence));

        List<DonacionIndependiente> resultado = ctx.gestor.generarDonacionesIndependientes(donacion);

        assertEquals(1, resultado.size());
        assertEquals(2, resultado.get(0).getBienes().size());
    }

    @Test
    @DisplayName("Perecederos con DISTINTA fecha de vencimiento se separan")
    void perecederosDistintoVencimientoSeSeparan() {
        Donacion donacion = Fixtures.donacion(donante,
                new BienDonadoPerecedero(1, bienTomate, LocalDate.now().plusDays(5)),
                new BienDonadoPerecedero(2, bienTomate, LocalDate.now().plusDays(9)));

        List<DonacionIndependiente> resultado = ctx.gestor.generarDonacionesIndependientes(donacion);

        assertEquals(2, resultado.size());
    }

    // ------------------------------------------------------------------ vencidos

    @Test
    @DisplayName("Un bien perecedero ya vencido se descarta y el resto igual se segmenta")
    void bienVencidoSeDescarta() {
        Donacion donacion = Fixtures.donacion(donante,
                new BienDonadoPerecedero(1, bienTomate, LocalDate.now().minusDays(1)),
                new BienDonado(2, bienMesa));

        List<DonacionIndependiente> resultado = ctx.gestor.generarDonacionesIndependientes(donacion);

        assertEquals(1, resultado.size());
        assertEquals(bienMesa.getSubcategoria().getId(), resultado.get(0).getSubcategoria().getId());
    }

    @Test
    @DisplayName("Si TODOS los bienes están vencidos no se crea ninguna donación independiente, pero la donación queda segmentada")
    void todoVencido() {
        Donacion donacion = Fixtures.donacion(donante,
                new BienDonadoPerecedero(1, bienTomate, LocalDate.now().minusDays(3)));

        List<DonacionIndependiente> resultado = ctx.gestor.generarDonacionesIndependientes(donacion);

        assertTrue(resultado.isEmpty());
        assertTrue(donacion.getFueSegmentada());
        verify(ctx.donacionIndependienteRepository, never()).save(any(DonacionIndependiente.class));
    }

    // ------------------------------------------------------------------ incentivos

    @Test
    @DisplayName("Después de segmentar se informa a Incentivos el donante y sus donaciones independientes")
    void avisaAIncentivos() {
        Donacion donacion = Fixtures.donacion(donante,
                new BienDonado(2, bienMesa), new BienDonado(4, bienSilla));

        ctx.gestor.generarDonacionesIndependientes(donacion);

        ArgumentCaptor<DonacionesPorUUIDDTO> captor = ArgumentCaptor.forClass(DonacionesPorUUIDDTO.class);
        verify(ctx.incentivosService).enviarDonaciones(captor.capture());
        assertEquals(donante.getId(), captor.getValue().getDonante());
        assertEquals(2, captor.getValue().getDonaciones().size());
    }

    @Test
    @DisplayName("Si Incentivos está caído el error se propaga (no se traga)")
    void incentivosCaidoPropagaError() {
        doThrow(new ErrorConexionConIncentivosException()).when(ctx.incentivosService).enviarDonaciones(any());
        Donacion donacion = Fixtures.donacion(donante, new BienDonado(2, bienMesa));

        assertThrows(ErrorConexionConIncentivosException.class,
                () -> ctx.gestor.generarDonacionesIndependientes(donacion));
    }

    /**
     * [POSIBLE BUG - consistencia]
     * segmentarDonaciones() (el scheduler) llama a this.generarDonacionesIndependientes(...).
     * Esa llamada es "self-invocation": Spring NO aplica el @Transactional del método destino,
     * así que no hay transacción que haga rollback. Entonces si Incentivos falla DESPUÉS de haber
     * guardado todo, la donación queda marcada como segmentada en la BD, nunca se reintenta
     * (findByFueSegmentada(false) ya no la trae) e Incentivos jamás se entera.
     *
     * Este test espera el comportamiento correcto (que no se persista como segmentada si falla el aviso).
     * Con el código actual lo más probable es que FALLE.
     */
    @Test
    @DisplayName("[POSIBLE BUG] Si Incentivos falla, la donación NO debería quedar guardada como segmentada")
    void incentivosCaidoNoDejaDonacionSegmentadaEnBD() {
        Donacion donacion = Fixtures.donacion(donante, new BienDonado(2, bienMesa));
        when(ctx.donacionRepository.findByFueSegmentada(false)).thenReturn(List.of(donacion));
        doThrow(new ErrorConexionConIncentivosException()).when(ctx.incentivosService).enviarDonaciones(any());

        assertThrows(ErrorConexionConIncentivosException.class, () -> ctx.gestor.segmentarDonaciones());

        verify(ctx.donacionRepository, never()).save(donacion);
    }

    // ------------------------------------------------------------------ schedulers

    @Test
    @DisplayName("segmentarDonaciones() procesa todas las donaciones pendientes")
    void segmentaTodasLasPendientes() {
        Donacion d1 = Fixtures.donacion(donante, new BienDonado(1, bienMesa));
        Donacion d2 = Fixtures.donacion(donante, new BienDonado(1, bienSilla), new BienDonado(1, bienMesa));
        when(ctx.donacionRepository.findByFueSegmentada(false)).thenReturn(List.of(d1, d2));

        List<DonacionIndependiente> resultado = ctx.gestor.segmentarDonaciones();

        assertEquals(3, resultado.size());          // 1 de d1 + 2 de d2
        assertTrue(d1.getFueSegmentada());
        assertTrue(d2.getFueSegmentada());
        verify(ctx.incentivosService, times(2)).enviarDonaciones(any());
    }

    @Test
    @DisplayName("segmentarDonaciones() sin pendientes no hace nada")
    void sinPendientesNoHaceNada() {
        when(ctx.donacionRepository.findByFueSegmentada(false)).thenReturn(List.of());

        assertTrue(ctx.gestor.segmentarDonaciones().isEmpty());

        verifyNoInteractions(ctx.incentivosService);
    }

    @Test
    @DisplayName("cambiarEstadoDonacionesVencidas() pasa a VENCIDA todas las que devuelve el repositorio")
    void marcaVencidas() {
        Donacion donacion = Fixtures.donacion(donante, new BienDonado(1, bienMesa));
        DonacionIndependiente di1 = Fixtures.independiente(donacion, bienMesa.getSubcategoria(), null, EstadoDeDonacion.EN_DEPOSITO);
        DonacionIndependiente di2 = Fixtures.independiente(donacion, bienMesa.getSubcategoria(), null, EstadoDeDonacion.EN_DEPOSITO);
        when(ctx.donacionIndependienteRepository.findDonacionesIndependientesVencidadEnDeposito())
                .thenReturn(List.of(di1, di2));

        ctx.gestor.cambiarEstadoDonacionesVencidas();

        assertEquals(EstadoDeDonacion.VENCIDA, di1.getEstadoActual().getEstado());
        assertEquals(EstadoDeDonacion.VENCIDA, di2.getEstadoActual().getEstado());
        verify(ctx.donacionIndependienteRepository).save(di1);
        verify(ctx.donacionIndependienteRepository).save(di2);
    }

    @Test
    @DisplayName("cambiarEstadoDonacionesVencidas() sin vencidas no guarda nada")
    void sinVencidasNoGuardaNada() {
        when(ctx.donacionIndependienteRepository.findDonacionesIndependientesVencidadEnDeposito())
                .thenReturn(List.of());

        ctx.gestor.cambiarEstadoDonacionesVencidas();

        verify(ctx.donacionIndependienteRepository, never()).save(any(DonacionIndependiente.class));
    }
}
