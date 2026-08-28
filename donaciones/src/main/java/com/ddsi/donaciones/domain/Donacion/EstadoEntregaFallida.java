package com.ddsi.donaciones.domain.Donacion;

import java.time.LocalDate;

public class EstadoEntregaFallida extends EstadoDonacion {
    private String justificacion;

    public EstadoEntregaFallida(LocalDate fechaInicio, String justificacion) throws Exception{
        if(justificacion==null) throw new Exception();
        super(EstadoDeDonacion.ENTREGA_FALLIDA, fechaInicio);
        this.justificacion = justificacion;
    }

    public String getJustificacion() {
        return justificacion;
    }
}
