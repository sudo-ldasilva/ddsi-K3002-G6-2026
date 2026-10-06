package com.ddsi.donaciones.domain.EntidadBeneficiaria;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;
import java.util.List;

@Entity
@DiscriminatorValue("Periodo")
public class CampaniaNecesidadPeriodo extends  CampaniaNecesidad {

    @ManyToOne
    @JoinColumn(name = "ID_Campania_Necesidad_Recurrente", nullable = false)
    private CampaniaNecesidadRecurrente campaniaRecurrente;


    public CampaniaNecesidadPeriodo() {
    }

    public CampaniaNecesidadPeriodo(EntidadBeneficiaria entidadBeneficiaria, String descripcion, LocalDate fechaInicio, CampaniaNecesidadRecurrente campaniaRecurrente, List<NecesidadIndividual> necesidades, boolean activo) {
        if(campaniaRecurrente==null) throw new UnprocessableEntityException();
        super(entidadBeneficiaria, descripcion, necesidades, fechaInicio, activo);
        this.campaniaRecurrente = campaniaRecurrente;
    }


    public CampaniaNecesidadRecurrente getCampaniaRecurrente() {
        return campaniaRecurrente;
    }


    public void setCampaniaRecurrente(CampaniaNecesidadRecurrente campaniaRecurrente) {
        this.campaniaRecurrente = campaniaRecurrente;
    }
}
