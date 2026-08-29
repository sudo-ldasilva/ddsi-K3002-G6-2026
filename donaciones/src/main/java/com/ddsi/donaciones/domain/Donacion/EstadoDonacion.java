package com.ddsi.donaciones.domain.Donacion;

import java.time.LocalDate;

public class EstadoDonacion {
    protected EstadoDeDonacion estado;
    protected LocalDate fechaInicio ;

    public EstadoDonacion(EstadoDeDonacion estado, LocalDate fechaInicio) {
        if(estado==null) throw new RuntimeException();
        if(fechaInicio==null) throw new RuntimeException();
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
