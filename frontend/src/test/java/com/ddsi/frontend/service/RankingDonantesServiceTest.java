package com.ddsi.frontend.service;

import com.ddsi.frontend.client.IncentivosClient;
import com.ddsi.frontend.client.IncentivosClient.PosicionRanking;
import com.ddsi.frontend.client.IncentivosClient.Ranking;
import com.ddsi.frontend.panel.Modelos;
import org.junit.jupiter.api.Test;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** El ranking lo calcula incentivos: el front lo pide por mes y lo muestra tal cual, sin recalcular. */
class RankingDonantesServiceTest {

    private final IncentivosClient incentivos = mock(IncentivosClient.class);
    private final RankingDonantesService servicio = new RankingDonantesService(incentivos);

    @Test
    void muestraElRankingDeIncentivosDelMesPedidoEnSuOrden() {
        YearMonth noviembre = YearMonth.of(2026, 11);
        when(incentivos.ranking(noviembre)).thenReturn(new Ranking(2026, 11, List.of(
                new PosicionRanking(1, UUID.randomUUID(), "Ana", 4),
                new PosicionRanking(2, UUID.randomUUID(), "Beto", 2))));

        List<Modelos.PosicionRanking> filas = servicio.ranking(noviembre);

        assertEquals(List.of("Ana", "Beto"), filas.stream().map(f -> f.donante).toList());
        assertEquals(List.of(4, 2), filas.stream().map(f -> f.insignias).toList());
    }

    @Test
    void mesSinInsigniasNoTieneFilas() {
        YearMonth enero = YearMonth.of(2026, 1);
        when(incentivos.ranking(enero)).thenReturn(new Ranking(2026, 1, List.of()));

        assertEquals(List.of(), servicio.ranking(enero));
    }

    @Test
    void soloEstanCerradosLosMesesAnterioresAlActual() {
        assertEquals(YearMonth.now().minusMonths(1), servicio.ultimoMesCerrado());
        assertTrue(servicio.estaCerrado(YearMonth.now().minusMonths(1)));
        assertFalse(servicio.estaCerrado(YearMonth.now()));
        assertFalse(servicio.estaCerrado(YearMonth.now().plusMonths(1)));
    }

    @Test
    void elSelectorDeAniosEmpiezaPorElDelUltimoMesCerrado() {
        List<Integer> anios = servicio.aniosDisponibles();

        assertEquals(RankingDonantesService.ANIOS_EN_SELECTOR, anios.size());
        assertEquals(servicio.ultimoMesCerrado().getYear(), anios.getFirst());
    }

    @Test
    void nombreDelMesEnCastellano() {
        assertEquals("Noviembre 2026", RankingDonantesService.nombre(YearMonth.of(2026, 11)));
        assertEquals("Enero", RankingDonantesService.nombreMes(1));
    }
}