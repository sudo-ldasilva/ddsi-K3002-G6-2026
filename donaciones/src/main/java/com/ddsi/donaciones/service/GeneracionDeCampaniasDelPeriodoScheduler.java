package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadRecurrente;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;

public class GeneracionDeCampaniasDelPeriodoScheduler {

    private GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;

    @Autowired
    public GeneracionDeCampaniasDelPeriodoScheduler(GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias) {
        this.gestorEntidadesBeneficiarias = gestorEntidadesBeneficiarias;
    }

    private void crearCampaniasDelPeriodoDeEntidadBeneficiaria(EntidadBeneficiaria entidad) {
        entidad.getCampaniasRecurrentes().forEach(CampaniaNecesidadRecurrente::crearSiguientePeriodoSiEsNecesario);
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void crearTodasLasCampaniasDelPeriodo(){
        gestorEntidadesBeneficiarias.obtenerEntidadesBeneficiarias()
                                    .forEach(this::crearCampaniasDelPeriodoDeEntidadBeneficiaria);
    }

}
