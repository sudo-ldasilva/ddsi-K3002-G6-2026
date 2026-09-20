package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;

public class AlgoritmoPrioridadSubatendidos implements AlgoritmoSeleccion {

    @Autowired
    private Mapper mapper ;
    @Autowired
    private GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;

    @Override
    public Ranking generarRanking(DonacionIndependiente donacion) {
        ArrayList<CampaniaNecesidad> campaniasElegidas = new ArrayList<>();
        ArrayList<EntidadBeneficiaria> entidades = gestorEntidadesBeneficiarias.getEntidadesBeneficiarias().stream().
                map(eb -> mapper.toEntity(eb)).collect(Collectors.toCollection(ArrayList::new));
        entidades.stream().filter(e -> e.necesitaEstaSubcategoria(donacion.getSubcategoria()));
        entidades.sort(Comparator.comparing(EntidadBeneficiaria::getCantidadDeDonacionesDelCuatrimestre));

        for (int i =0; campaniasElegidas.size() < 10 && i < entidades.size();i++) {
            campaniasElegidas.addAll(entidades.get(i).getNecesidadesPorSubcategoria(donacion.getSubcategoria()));
        }

        campaniasElegidas = campaniasElegidas.stream()
                                             .limit(10)
                                             .collect(Collectors.toCollection(ArrayList::new));

        return new Ranking("Prioridad Subatendidos", campaniasElegidas);
    }
}
