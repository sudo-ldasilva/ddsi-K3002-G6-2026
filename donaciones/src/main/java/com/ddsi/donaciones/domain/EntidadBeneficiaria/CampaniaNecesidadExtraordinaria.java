package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;
import java.util.List;

@Entity
@DiscriminatorValue("Extraordinaria")
public class CampaniaNecesidadExtraordinaria extends CampaniaNecesidad {

    @Column(length = 50, nullable = false)
    @NotBlank
    private String situacionExcepcional;


    public CampaniaNecesidadExtraordinaria() {
    }

    public CampaniaNecesidadExtraordinaria(EntidadBeneficiaria entidadBeneficiaria, String descripcion, List<NecesidadIndividual> necesidades, String situacionExcepcional, LocalDate fechaInicio, boolean activo) {
        if(situacionExcepcional==null) throw new UnprocessableEntityException();
        super(entidadBeneficiaria, descripcion, necesidades, fechaInicio, activo);
        this.situacionExcepcional = situacionExcepcional;
    }


    public String getSituacionExcepcional() {
        return situacionExcepcional;
    }


    public void setSituacionExcepcional(String situacionExcepcional) {
        this.situacionExcepcional = situacionExcepcional;
    }
}
