package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

public class AlgoritmoCompatibilidadSemantica implements AlgoritmoSeleccion {

    private final CampaniaNecesidadRepository campaniaNecesidadRepository;

    @Autowired
    public AlgoritmoCompatibilidadSemantica(CampaniaNecesidadRepository campaniaNecesidadRepository) {
        this.campaniaNecesidadRepository = campaniaNecesidadRepository;
    }

    @Override
    public Ranking generarRanking(DonacionIndependiente donacion) {
        ArrayList<CampaniaNecesidad> campaniasElegidas = new ArrayList<>(campaniaNecesidadRepository.buscarCampaniasCompatibilidadSemantica(donacion.getSubcategoria(),
                PageRequest.of(0, 10))); //Indico que solo agarro los primeros 10
        return new Ranking("Compatibilidad Semántica", campaniasElegidas);
    }
}
