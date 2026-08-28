package com.ddsi.donaciones.domain.Donacion;

import java.time.LocalDate;

public class EstadoDonacion {
    protected EstadoDeDonacion estado;
    protected LocalDate fechaInicio ;

    public EstadoDonacion(EstadoDeDonacion estado, LocalDate fechaInicio) /*throws Exception*/ {
        // if(estado==null) throw new Exception();
        // if(fechaInicio==null) throw new Exception();
        this.estado = estado;
        this.fechaInicio = fechaInicio;
    }

    public EstadoDeDonacion getEstado() {
        return estado;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }
}
