package com.ddsi.donaciones.service;

import java.util.ArrayList;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import com.ddsi.donaciones.repository.RankingRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class AlgoritmoPrioridadSubatendidos implements AlgoritmoSeleccion {

    private final CampaniaNecesidadRepository campaniaNecesidadRepository;
    private final RankingRepository rankingRepository;

    public AlgoritmoPrioridadSubatendidos(CampaniaNecesidadRepository campaniaNecesidadRepository, RankingRepository rankingRepository) {
        this.campaniaNecesidadRepository = campaniaNecesidadRepository;
        this.rankingRepository = rankingRepository;
    }

    @Override
    public Ranking generarRanking(DonacionIndependiente donacion) {
        ArrayList<CampaniaNecesidad> campaniasElegidas = new ArrayList<>(campaniaNecesidadRepository.buscarCampaniasPrioridadSubatendidos(donacion.getSubcategoria(),
                PageRequest.of(0, 10))); //Obtengo las primeras 10 campanias de la query

        Ranking ranking = new Ranking("Prioridad Subatendidos", campaniasElegidas);
        return rankingRepository.save(ranking);
    }
}
