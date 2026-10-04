package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("1")
public class EstadoEntregaFallida extends EstadoDonacion {

    @Column(length = 50)
    private String justificacion;


    public EstadoEntregaFallida() {
    }

    public EstadoEntregaFallida(LocalDateTime fechaInicio, String justificacion) {
        if(justificacion==null) throw new UnprocessableEntityException();
        super(EstadoDeDonacion.ENTREGA_FALLIDA, fechaInicio);
        this.justificacion = justificacion;
    }


    public String getJustificacion() {
        return justificacion;
    }


    public void setJustificacion(String justificacion) {
        this.justificacion = justificacion;
    }

}
