package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.util.ArrayList;

@Entity
@DiscriminatorValue("Extraordinaria")
public class CampaniaNecesidadExtraordinaria extends CampaniaNecesidad {

    @Column
    private String situacionExcepcional;


    public CampaniaNecesidadExtraordinaria() {
    }

    public CampaniaNecesidadExtraordinaria(EntidadBeneficiaria entidadBeneficiaria, String descripcion, ArrayList<NecesidadIndividual> necesidades, String situacionExcepcional, LocalDate fechaInicio) {
        if(situacionExcepcional==null) throw new RuntimeException();
        super(entidadBeneficiaria, descripcion, necesidades, fechaInicio);
        this.situacionExcepcional = situacionExcepcional;
    }


    public String getSituacionExcepcional() {
        return situacionExcepcional;
    }


    public void setSituacionExcepcional(String situacionExcepcional) {
        this.situacionExcepcional = situacionExcepcional;
    }
}
