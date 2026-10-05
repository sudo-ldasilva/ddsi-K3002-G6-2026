package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import org.springframework.beans.factory.annotation.Autowired;

public class AlgoritmoCompatibilidadSemantica implements AlgoritmoSeleccion {

    private final GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;

    @Autowired
    public AlgoritmoCompatibilidadSemantica(GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias) {
        this.gestorEntidadesBeneficiarias = gestorEntidadesBeneficiarias;
    }

    @Override
    public Ranking generarRanking(DonacionIndependiente donacion) {
        ArrayList<CampaniaNecesidad> campaniasElegidas = gestorEntidadesBeneficiarias.obtenerEntidadesBeneficiarias()
                                                                                     .stream()
                                                                                     .flatMap(e -> e.getNecesidades().stream())
                                                                                     .filter(n -> n.isActivo() && n.necesitaEstaSubcategoria(donacion.getSubcategoria()))
                                                                                     .sorted(Comparator.comparing(CampaniaNecesidad::getFechaInicio).reversed())
                                                                                     .limit(10)
                                                                                     .collect(Collectors.toCollection(ArrayList::new));
        return new Ranking("Compatibilidad Semántica", campaniasElegidas);
    }
}
