package com.ddsi.donaciones.service;

import java.util.ArrayList;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class AlgoritmoPrioridadSubatendidos implements AlgoritmoSeleccion {

    private final CampaniaNecesidadRepository campaniaNecesidadRepository;

    public AlgoritmoPrioridadSubatendidos(CampaniaNecesidadRepository campaniaNecesidadRepository) {
        this.campaniaNecesidadRepository = campaniaNecesidadRepository;
    }

    @Override
    public Ranking generarRanking(DonacionIndependiente donacion) {
        ArrayList<CampaniaNecesidad> campaniasElegidas = new ArrayList<>(campaniaNecesidadRepository.buscarCampaniasPrioridadSubatendidos(donacion.getSubcategoria(),
                PageRequest.of(0, 10))); //Obtengo las primeras 10 campanias de la query

        return new Ranking("Prioridad Subatendidos", campaniasElegidas);
    }
}
