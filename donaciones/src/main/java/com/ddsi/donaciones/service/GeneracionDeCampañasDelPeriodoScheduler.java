package com.ddsi.donaciones.service;

import com.ddsi.donaciones.mapper.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;

public class GeneracionDeCampañasDelPeriodoScheduler {

    @Autowired
    private Mapper mapper;
    @Autowired
    private GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;

    private void crearCampañasDelPeriodoDeEntidadBeneficiaria(EntidadBeneficiaria entidad) {
        entidad.getCampañasRecurrentes().forEach(cr -> cr.crearSiguientePeriodoSiEsNecesario());
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void crearTodasLasCampañasDelPeriodo(){
        gestorEntidadesBeneficiarias.getEntidadesBeneficiarias()
                                    .forEach(e -> crearCampañasDelPeriodoDeEntidadBeneficiaria(mapper.toEntity(e)));
    }

}
