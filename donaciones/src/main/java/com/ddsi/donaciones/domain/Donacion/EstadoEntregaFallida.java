package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.JustificacionDeEntregaFallidaVaciaException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("1")
public class EstadoEntregaFallida extends EstadoDonacion {

    @Column(length = 50)
    @NotBlank
    private String justificacion;


    public EstadoEntregaFallida() {
    }

    public EstadoEntregaFallida(LocalDateTime fechaInicio, String justificacion) {
        if(justificacion==null || justificacion=="") throw new JustificacionDeEntregaFallidaVaciaException();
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
