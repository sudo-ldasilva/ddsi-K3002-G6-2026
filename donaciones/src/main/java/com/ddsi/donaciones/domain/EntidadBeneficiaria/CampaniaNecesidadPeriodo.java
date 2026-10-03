package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;
import java.util.ArrayList;

@Entity
@DiscriminatorValue("Periodo")
public class CampaniaNecesidadPeriodo extends  CampaniaNecesidad {

    @ManyToOne
    @JoinColumn(name = "ID_Campania_Necesidad_Recurrente")
    private CampaniaNecesidadRecurrente campaniaRecurrente;


    public CampaniaNecesidadPeriodo() {
    }

    public CampaniaNecesidadPeriodo(EntidadBeneficiaria entidadBeneficiaria, String descripcion, LocalDate fechaInicio, CampaniaNecesidadRecurrente campaniaRecurrente, ArrayList<NecesidadIndividual> necesidades) {
        if(campaniaRecurrente==null) throw new RuntimeException();
        super(entidadBeneficiaria, descripcion, necesidades, fechaInicio);
        this.campaniaRecurrente = campaniaRecurrente;
    }


    public CampaniaNecesidadRecurrente getCampaniaRecurrente() {
        return campaniaRecurrente;
    }


    public void setCampaniaRecurrente(CampaniaNecesidadRecurrente campaniaRecurrente) {
        this.campaniaRecurrente = campaniaRecurrente;
    }
}
