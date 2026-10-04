package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("Perecedero")
public class BienPerecedero extends Bien {

    @Column
    private LocalDate fechaVencimiento;


    public BienPerecedero() {
    }

    public BienPerecedero(String descripcion, String foto, Subcategoria subcategoria, LocalDate fechaVencimiento, double peso, double volumen) {
        if(!subcategoria.getCategoria().getEsPerecedero()) throw new UnprocessableEntityException();
        super(descripcion, foto, subcategoria, peso, volumen);
        this.fechaVencimiento = fechaVencimiento;
    }


    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }


    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }


    public boolean estaVencido() {
        return fechaVencimiento.isBefore(LocalDate.now());
    }

}
