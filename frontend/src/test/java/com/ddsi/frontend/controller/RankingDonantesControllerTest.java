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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Página /ranking-donantes: selector de mes y año sin límite hacia atrás, y solo meses ya cerrados. */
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
        assertEquals(ultimo.getYear(), model.get("ultimoAnio"));
        assertEquals(ultimo.getMonthValue(), model.get("ultimoMes"));
    }

    @Test
    void elMesEnCursoNoSeConsultaYSeAvisa() {
        YearMonth actual = YearMonth.now();
        ExtendedModelMap model = new ExtendedModelMap();

        controller.rankingDonantes(actual.getYear(), actual.getMonthValue(), model);

        assertNotNull(model.get("error"));
        assertEquals(List.of(), model.get("entradas"));
        verify(incentivos, never()).ranking(any());
    }

    @Test
    void unMesViejoSeConsultaSinLimiteDeAnio() {
        YearMonth viejo = YearMonth.of(2001, 3);
        when(incentivos.ranking(viejo)).thenReturn(new Ranking(2001, 3, List.of()));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.rankingDonantes(2001, 3, model);

        assertNull(model.get("error"));
        assertEquals(2001, model.get("anio"));
        assertEquals("Marzo 2001", model.get("mesNombre"));
        verify(incentivos).ranking(viejo);
    }

    @Test
    void unAnioFuturoNoSeConsultaYSeAvisa() {
        ExtendedModelMap model = new ExtendedModelMap();

        controller.rankingDonantes(YearMonth.now().getYear() + 1, 1, model);

        assertNotNull(model.get("error"));
        verify(incentivos, never()).ranking(any());
    }
}