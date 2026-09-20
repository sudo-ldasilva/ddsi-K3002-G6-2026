package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import java.time.LocalDate;
import java.util.ArrayList;

public class CampaniaNecesidadPeriodo extends  CampaniaNecesidad {
    private LocalDate fechaInicio;
    private CampaniaNecesidadRecurrente campaniaRecurrente;

    public CampaniaNecesidadPeriodo(EntidadBeneficiaria entidadBeneficiaria, String descripcion, LocalDate fechaInicio, CampaniaNecesidadRecurrente campaniaRecurrente, ArrayList<NecesidadIndividual> necesidades) {
        if(campaniaRecurrente==null) throw new RuntimeException();
        super(entidadBeneficiaria, descripcion, necesidades, fechaInicio);
        this.campaniaRecurrente = campaniaRecurrente;
    }

    public CampaniaNecesidadRecurrente getCampaniaRecurrente() {
        return campaniaRecurrente;
    }
}
