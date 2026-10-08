package com.ddsi.donaciones.service;

import java.util.ArrayList;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import com.ddsi.donaciones.repository.RankingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class AlgoritmoCompatibilidadSemantica implements AlgoritmoSeleccion {

    private final CampaniaNecesidadRepository campaniaNecesidadRepository;
    private final RankingRepository rankingRepository;

    @Autowired
    public AlgoritmoCompatibilidadSemantica(CampaniaNecesidadRepository campaniaNecesidadRepository, RankingRepository rankingRepository) {
        this.campaniaNecesidadRepository = campaniaNecesidadRepository;
        this.rankingRepository = rankingRepository;
    }

    @Override
    public Ranking generarRanking(DonacionIndependiente donacion) {
        ArrayList<CampaniaNecesidad> campaniasElegidas = new ArrayList<>(campaniaNecesidadRepository.buscarCampaniasCompatibilidadSemantica(donacion.getSubcategoria(),
                PageRequest.of(0, 10))); //Indico que solo agarro los primeros 10
        Ranking ranking = new Ranking("Compatibilidad Semántica", campaniasElegidas);
        return rankingRepository.save(ranking);
    }
}
