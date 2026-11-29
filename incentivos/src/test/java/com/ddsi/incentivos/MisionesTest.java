package com.ddsi.incentivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.domain.Incentivos.MisionCompletitud;
import com.ddsi.incentivos.domain.Incentivos.MisionDonacionExitosa;
import com.ddsi.incentivos.domain.Incentivos.MisionHabilDonador;
import com.ddsi.incentivos.domain.Incentivos.MisionRacha;
import com.ddsi.incentivos.repository.DonacionRepository;

/**
 * Tests unitarios de las distintas misiones. Son lógica de dominio pura:
 * no se levanta Spring, y el único colaborador externo (DonacionRepository,
 * usado por MisionRacha) se mockea con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class MisionesTest {

    @Mock
    private DonacionRepository donacionRepository;

    private UUID uuidDonante;
    private Donante donante;

    @BeforeEach
    void setUp() {
        uuidDonante = UUID.randomUUID();
        donante = new Donante(uuidDonante, "Rodolfo", new Categoria("Colaborador", new ArrayList<>(), null), 0, new ArrayList<>(), true);
    }

    private DonacionIndependiente donacion(Long categoria, int cantidadBienes, boolean entregada, LocalDate fecha) {
        return new DonacionIndependiente(UUID.randomUUID(), categoria, donante, cantidadBienes, entregada, fecha);
    }

    // ---------------------------------------------------------------- Mision.misionCumplida

    @Test
    void misionCumplida_cuandoElProgresoAlcanzaLaCantidadNecesaria_devuelveInsigniaDeEsaMision() {
        Mision mision = new MisionHabilDonador("Hábil donador", 5, "bienes");
        donante.setProgresoActual(5);

        Insignia insignia = mision.misionCumplida(donante);

        assertNotNull(insignia);
        assertSame(mision, insignia.getMision());
        assertEquals(LocalDate.now(), insignia.getFechaCompletada());
    }

    @Test
    void misionCumplida_cuandoElProgresoSuperaLaCantidadNecesaria_tambienDevuelveInsignia() {
        Mision mision = new MisionHabilDonador("Hábil donador", 5, "bienes");
        donante.setProgresoActual(9);

        assertNotNull(mision.misionCumplida(donante));
    }

    @Test
    void misionCumplida_cuandoElProgresoNoAlcanza_devuelveNull() {
        Mision mision = new MisionHabilDonador("Hábil donador", 5, "bienes");
        donante.setProgresoActual(4);

        assertNull(mision.misionCumplida(donante));
    }

    // ---------------------------------------------------------------- MisionHabilDonador

    @Test
    void habilDonador_conUnaDonacionMasGrandeQueElProgreso_tomaLaCantidadDeBienesDeLaDonacion() {
        Mision mision = new MisionHabilDonador("Hábil donador", 10, "bienes");
        donante.setProgresoActual(3);

        int progreso = mision.calcularProgreso(donante, donacion(1L, 7, false, LocalDate.now()));

        assertEquals(7, progreso);
    }

    @Test
    void habilDonador_conUnaDonacionMasChicaQueElProgreso_conservaElProgresoAnterior() {
        Mision mision = new MisionHabilDonador("Hábil donador", 10, "bienes");
        donante.setProgresoActual(6);

        int progreso = mision.calcularProgreso(donante, donacion(1L, 2, false, LocalDate.now()));

        assertEquals(6, progreso);
    }

    // ---------------------------------------------------------------- MisionDonacionExitosa

    @Test
    void donacionExitosa_conDonacionEntregada_sumaUnoAlProgreso() {
        Mision mision = new MisionDonacionExitosa("Entregas exitosas", 3, "entregas");
        donante.setProgresoActual(1);

        int progreso = mision.calcularProgreso(donante, donacion(1L, 4, true, LocalDate.now()));

        assertEquals(2, progreso);
    }

    @Test
    void donacionExitosa_conDonacionNoEntregada_noModificaElProgreso() {
        Mision mision = new MisionDonacionExitosa("Entregas exitosas", 3, "entregas");
        donante.setProgresoActual(1);

        int progreso = mision.calcularProgreso(donante, donacion(1L, 4, false, LocalDate.now()));

        assertEquals(1, progreso);
    }

    // ---------------------------------------------------------------- MisionCompletitud

    @Test
    void completitud_sinDonaciones_progresoCero() {
        Mision mision = new MisionCompletitud("Variedad", 3, "categorías");

        assertEquals(0, mision.calcularProgreso(donante, donacion(1L, 1, false, LocalDate.now())));
    }

    @Test
    void completitud_cuentaCategoriasDistintasSinRepetir() {
        Mision mision = new MisionCompletitud("Variedad", 3, "categorías");
        donante.setDonaciones(new ArrayList<>(List.of(
                donacion(1L, 1, false, LocalDate.now()),
                donacion(1L, 5, false, LocalDate.now()),
                donacion(2L, 2, false, LocalDate.now()))));

        assertEquals(2, mision.calcularProgreso(donante, donacion(2L, 2, false, LocalDate.now())));
    }

    @Test
    void completitud_ignoraDonacionesAnterioresALaUltimaInsignia() {
        Mision mision = new MisionCompletitud("Variedad", 3, "categorías");
        LocalDate hoy = LocalDate.now();
        donante.agregarInsignia(new Insignia(hoy, mision));
        donante.setDonaciones(new ArrayList<>(List.of(
                donacion(1L, 1, false, hoy.minusDays(3)),   // anterior a la insignia: no cuenta
                donacion(2L, 1, false, hoy.minusDays(1)),   // anterior a la insignia: no cuenta
                donacion(3L, 1, false, hoy))));             // el mismo día de la insignia: sí cuenta (inclusive)

        assertEquals(1, mision.calcularProgreso(donante, donacion(3L, 1, false, hoy)));
    }

    @Test
    void completitud_ignoraDonacionesSinFechaOSinCategoria() {
        Mision mision = new MisionCompletitud("Variedad", 3, "categorías");
        donante.setDonaciones(new ArrayList<>(List.of(
                donacion(1L, 1, false, null),                 // sin fecha
                donacion(null, 1, false, LocalDate.now()),    // sin categoría
                donacion(2L, 1, false, LocalDate.now()))));

        assertEquals(1, mision.calcularProgreso(donante, donacion(2L, 1, false, LocalDate.now())));
    }

    // ---------------------------------------------------------------- MisionRacha

    private void donaronEnLosMeses(YearMonth... meses) {
        List<Object[]> filas = new ArrayList<>();
        for (YearMonth mes : meses) {
            filas.add(new Object[] { mes.getYear(), mes.getMonthValue() });
        }
        when(donacionRepository.obtenerMesesConDonaciones(uuidDonante)).thenReturn(filas);
    }

    private Mision racha(int mesesNecesarios) {
        return new MisionRacha("Racha", mesesNecesarios, "meses", donacionRepository);
    }

    @Test
    void racha_conMesesConsecutivosHastaElMesActual_cuentaTodosLosMeses() {
        YearMonth actual = YearMonth.now();
        donaronEnLosMeses(actual, actual.minusMonths(1), actual.minusMonths(2));

        int progreso = racha(5).calcularProgreso(donante, donacion(1L, 1, false, LocalDate.now()));

        assertEquals(3, progreso);
    }

    @Test
    void racha_sinDonarTodaviaEnElMesActual_cuentaDesdeElMesAnterior() {
        YearMonth actual = YearMonth.now();
        donaronEnLosMeses(actual.minusMonths(1), actual.minusMonths(2));

        int progreso = racha(5).calcularProgreso(donante, donacion(1L, 1, false, LocalDate.now()));

        assertEquals(2, progreso);
    }

    @Test
    void racha_conUnMesSinDonar_cortaLaRacha() {
        YearMonth actual = YearMonth.now();
        donaronEnLosMeses(actual, actual.minusMonths(2), actual.minusMonths(3)); // falta el mes anterior

        int progreso = racha(5).calcularProgreso(donante, donacion(1L, 1, false, LocalDate.now()));

        assertEquals(1, progreso);
    }

    @Test
    void racha_sinDonarNiEsteMesNiElAnterior_progresoCero() {
        YearMonth actual = YearMonth.now();
        donaronEnLosMeses(actual.minusMonths(3), actual.minusMonths(4));

        int progreso = racha(5).calcularProgreso(donante, donacion(1L, 1, false, LocalDate.now()));

        assertEquals(0, progreso);
    }

    @Test
    void racha_conMasMesesQueLosNecesarios_noSuperaLaCantidadNecesaria() {
        YearMonth actual = YearMonth.now();
        donaronEnLosMeses(actual, actual.minusMonths(1), actual.minusMonths(2), actual.minusMonths(3), actual.minusMonths(4));

        int progreso = racha(3).calcularProgreso(donante, donacion(1L, 1, false, LocalDate.now()));

        assertEquals(3, progreso);
    }

    @Test
    void racha_sinNingunaDonacionRegistrada_progresoCero() {
        when(donacionRepository.obtenerMesesConDonaciones(uuidDonante)).thenReturn(new ArrayList<>());

        int progreso = racha(3).calcularProgreso(donante, donacion(1L, 1, false, LocalDate.now()));

        assertEquals(0, progreso);
    }
}
