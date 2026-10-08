package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

public class AlgoritmoPrioridadSubatendidos implements AlgoritmoSeleccion {

    @Autowired
    private CampaniaNecesidadRepository campaniaNecesidadRepository;

    @Override
    public Ranking generarRanking(DonacionIndependiente donacion) {
        ArrayList<CampaniaNecesidad> campaniasElegidas = new ArrayList<>(campaniaNecesidadRepository.buscarCampaniasPrioridadSubatendidos(donacion.getSubcategoria(),
                PageRequest.of(0, 10))); //Obtengo las primeras 10 campanias de la query

        return new Ranking("Prioridad Subatendidos", campaniasElegidas);
    }
}
