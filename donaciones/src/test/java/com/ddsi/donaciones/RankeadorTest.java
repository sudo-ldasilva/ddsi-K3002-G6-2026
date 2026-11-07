package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.service.AlgoritmoSeleccion;
import com.ddsi.donaciones.service.GestorDonaciones;
import com.ddsi.donaciones.service.Rankeador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.repository.RankingRepository;

/**
 * Tests unitarios de Rankeador: combina los rankings de los distintos algoritmos de selección.
 * Los algoritmos, el gestor de donaciones y el repositorio están mockeados.
 */
@ExtendWith(MockitoExtension.class)
class RankeadorTest {

    @Mock private AlgoritmoSeleccion algoritmo1;
    @Mock private AlgoritmoSeleccion algoritmo2;
    @Mock private GestorDonaciones gestorDonaciones;
    @Mock private RankingRepository rankingRepository;
    @Mock private DonacionIndependiente donacion;

    private Rankeador rankeador;
    private UUID uuidDonacion;

    private CampaniaNecesidad c1;
    private CampaniaNecesidad c2;
    private CampaniaNecesidad c3;
    private CampaniaNecesidad c4;

    @BeforeEach
    void setUp() {
        rankeador = new Rankeador(List.of(algoritmo1, algoritmo2), gestorDonaciones, rankingRepository);
        uuidDonacion = UUID.randomUUID();
        c1 = mock(CampaniaNecesidad.class);
        c2 = mock(CampaniaNecesidad.class);
        c3 = mock(CampaniaNecesidad.class);
        c4 = mock(CampaniaNecesidad.class);
        when(gestorDonaciones.getDonacionIndependienteByUUID(uuidDonacion)).thenReturn(donacion);
    }

    @Test
    void generarRankings_siLosAlgoritmosCoincidenEnAlgunasCampanias_devuelveUnRankingFinalConLasCompartidas() {
        when(algoritmo1.generarRanking(donacion)).thenReturn(new Ranking("Prioridad Subatendidos", new ArrayList<>(List.of(c1, c2, c3))));
        when(algoritmo2.generarRanking(donacion)).thenReturn(new Ranking("Compatibilidad Semántica", new ArrayList<>(List.of(c2, c3, c4))));

        List<Ranking> rankings = rankeador.generarRankings(uuidDonacion);

        assertEquals(1, rankings.size());
        assertEquals("final", rankings.get(0).getAlgoritmo());
        assertEquals(List.of(c2, c3), rankings.get(0).getCampanias());
        ArgumentCaptor<Ranking> guardado = ArgumentCaptor.forClass(Ranking.class);
        verify(rankingRepository).save(guardado.capture());
        assertSame(rankings.get(0), guardado.getValue());
    }

    @Test
    void generarRankings_laInterseccionConservaElOrdenDelPrimerAlgoritmo() {
        when(algoritmo1.generarRanking(donacion)).thenReturn(new Ranking("A", new ArrayList<>(List.of(c3, c1, c2))));
        when(algoritmo2.generarRanking(donacion)).thenReturn(new Ranking("B", new ArrayList<>(List.of(c1, c2, c3))));

        List<Ranking> rankings = rankeador.generarRankings(uuidDonacion);

        assertEquals(List.of(c3, c1, c2), rankings.get(0).getCampanias());
    }

    @Test
    void generarRankings_siNoHayCampaniasEnComun_devuelveLosRankingsDeCadaAlgoritmoSinGuardar() {
        Ranking r1 = new Ranking("Prioridad Subatendidos", new ArrayList<>(List.of(c1, c2)));
        Ranking r2 = new Ranking("Compatibilidad Semántica", new ArrayList<>(List.of(c3, c4)));
        when(algoritmo1.generarRanking(donacion)).thenReturn(r1);
        when(algoritmo2.generarRanking(donacion)).thenReturn(r2);

        List<Ranking> rankings = rankeador.generarRankings(uuidDonacion);

        assertEquals(List.of(r1, r2), rankings);
        verify(rankingRepository, never()).save(any());
    }

    @Test
    void generarRankings_siLosAlgoritmosNoEncuentranCampanias_devuelveLosRankingsVacios() {
        Ranking r1 = new Ranking("A", new ArrayList<>());
        Ranking r2 = new Ranking("B", new ArrayList<>());
        when(algoritmo1.generarRanking(donacion)).thenReturn(r1);
        when(algoritmo2.generarRanking(donacion)).thenReturn(r2);

        List<Ranking> rankings = rankeador.generarRankings(uuidDonacion);

        assertEquals(2, rankings.size());
        assertTrue(rankings.get(0).getCampanias().isEmpty());
        verify(rankingRepository, never()).save(any());
    }

    @Test
    void generarRankings_ejecutaCadaAlgoritmoSobreLaDonacionIndependienteIndicada() {
        when(algoritmo1.generarRanking(donacion)).thenReturn(new Ranking("A", new ArrayList<>(List.of(c1))));
        when(algoritmo2.generarRanking(donacion)).thenReturn(new Ranking("B", new ArrayList<>(List.of(c1))));

        rankeador.generarRankings(uuidDonacion);

        verify(algoritmo1).generarRanking(donacion);
        verify(algoritmo2).generarRanking(donacion);
        verify(gestorDonaciones, times(2)).getDonacionIndependienteByUUID(uuidDonacion);
    }
}
