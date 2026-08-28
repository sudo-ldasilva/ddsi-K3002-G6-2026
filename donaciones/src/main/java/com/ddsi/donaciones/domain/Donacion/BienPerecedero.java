package com.ddsi.donaciones.domain.Donacion;

import java.time.LocalDate;

public class BienPerecedero extends Bien {
    private LocalDate fechaVencimiento;

    public BienPerecedero(String descripcion, String foto, Subcategoria subcategoria, LocalDate fechaVencimiento) throws Exception {
        if(!subcategoria.getCategoria().esPerecedero()) throw new Exception();
        super(descripcion, foto, subcategoria);
        this.fechaVencimiento = fechaVencimiento;
    }

    public boolean estaVencido() {
        return fechaVencimiento.isBefore(LocalDate.now());
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }
}
