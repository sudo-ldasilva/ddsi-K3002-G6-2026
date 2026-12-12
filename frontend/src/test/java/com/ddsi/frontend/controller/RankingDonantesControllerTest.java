package com.ddsi.frontend.controller;

import com.ddsi.frontend.client.IncentivosClient;
import com.ddsi.frontend.client.IncentivosClient.PosicionRanking;
import com.ddsi.frontend.client.IncentivosClient.Ranking;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.service.DepositosService;
import com.ddsi.frontend.service.DonacionesPublicasService;
import com.ddsi.frontend.service.RankingDonantesService;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Página /ranking-donantes: selector de año y mes, y solo meses ya cerrados. */
class RankingDonantesControllerTest {

    private final IncentivosClient incentivos = mock(IncentivosClient.class);
    private final PaginasPublicasController controller = new PaginasPublicasController(
            mock(DonacionesPublicasService.class), mock(DepositosService.class),
            new RankingDonantesService(incentivos), new DatosPanel());

    @Test
    void sinParametrosMuestraElUltimoMesCerrado() {
        YearMonth ultimo = YearMonth.now().minusMonths(1);
        when(incentivos.ranking(ultimo)).thenReturn(new Ranking(ultimo.getYear(), ultimo.getMonthValue(),
                List.of(new PosicionRanking(1, UUID.randomUUID(), "Ana", 3))));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.rankingDonantes(null, null, model);

        assertEquals(ultimo.getYear(), model.get("anio"));
        assertEquals(ultimo.getMonthValue(), model.get("mes"));
        assertNull(model.get("error"));
        assertEquals(1, ((List<?>) model.get("entradas")).size());
        assertEquals(12, ((List<?>) model.get("meses")).size());
        assertInstanceOf(Integer.class, ((List<?>) model.get("anios")).getFirst());
    }

    @Test
    void elMesEnCursoNoSeConsultaYSeAvisa() {
        YearMonth ultimo = YearMonth.now().minusMonths(1);
        // En enero el último mes cerrado es diciembre del año anterior y no hay mes "en curso" elegible en el selector.
        assumeTrue(ultimo.getMonthValue() < 12);
        YearMonth actual = YearMonth.now();
        ExtendedModelMap model = new ExtendedModelMap();

        controller.rankingDonantes(actual.getYear(), actual.getMonthValue(), model);

        assertNotNull(model.get("error"));
        assertEquals(List.of(), model.get("entradas"));
        verify(incentivos, never()).ranking(any());
    }

    @Test
    void enElAnioActualLosMesesQueNoCerraronQuedanDeshabilitados() {
        YearMonth ultimo = YearMonth.now().minusMonths(1);
        when(incentivos.ranking(any())).thenReturn(new Ranking(ultimo.getYear(), ultimo.getMonthValue(), List.of()));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.rankingDonantes(ultimo.getYear(), ultimo.getMonthValue(), model);

        @SuppressWarnings("unchecked")
        List<PaginasPublicasController.OpcionMes> meses = (List<PaginasPublicasController.OpcionMes>) model.get("meses");
        for (PaginasPublicasController.OpcionMes m : meses)
            assertEquals(YearMonth.of(ultimo.getYear(), m.numero).isBefore(YearMonth.now()), m.cerrado, m.nombre);
    }
}
