package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.ddsi.donaciones.service.AlgoritmoCompatibilidadSemantica;
import com.ddsi.donaciones.service.AlgoritmoPrioridadSubatendidos;
import com.ddsi.donaciones.service.AlgoritmoSeleccion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import com.ddsi.donaciones.repository.RankingRepository;

/**
 * Tests unitarios de los dos algoritmos de selección de campañas.
 * Las consultas (que son JPQL) se mockean: acá se prueba lo que el algoritmo hace con el resultado.
 */
@ExtendWith(MockitoExtension.class)
class AlgoritmosSeleccionTest {

    @Mock private CampaniaNecesidadRepository campaniaRepository;
    @Mock private RankingRepository rankingRepository;
    @Mock private DonacionIndependiente donacion;
    @Mock private Subcategoria subcategoria;

    private List<CampaniaNecesidad> campanias;

    @BeforeEach
    void setUp() {
        campanias = new ArrayList<>(List.of(mock(CampaniaNecesidad.class), mock(CampaniaNecesidad.class)));
        when(donacion.getSubcategoria()).thenReturn(subcategoria);
        when(rankingRepository.save(any(Ranking.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void prioridadSubatendidos_pideLasPrimeras10CampaniasParaLaSubcategoriaYGuardaElRanking() {
        when(campaniaRepository.buscarCampaniasPrioridadSubatendidos(eq(subcategoria), eq(PageRequest.of(0, 10))))
                .thenReturn(campanias);
        AlgoritmoSeleccion algoritmo = new AlgoritmoPrioridadSubatendidos(campaniaRepository, rankingRepository);

        Ranking ranking = algoritmo.generarRanking(donacion);

        assertEquals("Prioridad Subatendidos", ranking.getAlgoritmo());
        assertEquals(campanias, ranking.getCampanias());
        assertEquals(LocalDate.now(), ranking.getFecha());
        ArgumentCaptor<Ranking> guardado = ArgumentCaptor.forClass(Ranking.class);
        verify(rankingRepository).save(guardado.capture());
        assertEquals(ranking, guardado.getValue());
    }

    @Test
    void compatibilidadSemantica_pideLasPrimeras10CampaniasParaLaSubcategoriaYGuardaElRanking() {
        when(campaniaRepository.buscarCampaniasCompatibilidadSemantica(eq(subcategoria), eq(PageRequest.of(0, 10))))
                .thenReturn(campanias);
        AlgoritmoSeleccion algoritmo = new AlgoritmoCompatibilidadSemantica(campaniaRepository, rankingRepository);

        Ranking ranking = algoritmo.generarRanking(donacion);

        assertEquals("Compatibilidad Semántica", ranking.getAlgoritmo());
        assertEquals(campanias, ranking.getCampanias());
        verify(rankingRepository).save(ranking);
    }

    @Test
    void prioridadSubatendidos_sinCampanias_generaUnRankingVacio() {
        when(campaniaRepository.buscarCampaniasPrioridadSubatendidos(eq(subcategoria), any()))
                .thenReturn(new ArrayList<>());
        AlgoritmoSeleccion algoritmo = new AlgoritmoPrioridadSubatendidos(campaniaRepository, rankingRepository);

        Ranking ranking = algoritmo.generarRanking(donacion);

        assertEquals(0, ranking.getCampanias().size());
    }
}
