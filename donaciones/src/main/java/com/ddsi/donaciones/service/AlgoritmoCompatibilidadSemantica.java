package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;

public class AlgoritmoCompatibilidadSemantica implements AlgoritmoSeleccion {
    @Override
    public Ranking generarRanking(DonacionIndependiente donacion) throws  Exception {
        ArrayList<CampaniaNecesidad> campaniasElegidas = GestorEntidadesBeneficiarias.getInstance()
                                                                                     .getEntidadesBeneficiarias()
                                                                                     .stream()
                                                                                     .flatMap(e -> e.getNecesidades().stream())
                                                                                     .filter(n -> n.necesitaEstaSubcategoria(donacion.getSubcategoria()))
                                                                                     .sorted(Comparator.comparing(CampaniaNecesidad::getFechaInicio).reversed())
                                                                                     .limit(10)
                                                                                     .collect(Collectors.toCollection(ArrayList::new));
        return new Ranking("Compatibilidad Semántica", campaniasElegidas);
    }
}
