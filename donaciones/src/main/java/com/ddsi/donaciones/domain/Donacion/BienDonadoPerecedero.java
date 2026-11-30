package com.ddsi.donaciones.domain.Donacion;

import com.ddsi.donaciones.errors.UnprocessableEntityException;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("Perecedero")
public class BienDonadoPerecedero extends BienDonado {

    @Column
    private LocalDate fechaVencimiento;


    public BienDonadoPerecedero() {
    }

    public BienDonadoPerecedero(int cantidad, Bien bien, String foto, LocalDate fechaVencimiento) {
        if(!bien.getSubcategoria().getCategoria().getEsPerecedero() || fechaVencimiento == null) throw new UnprocessableEntityException();
        super(cantidad, bien, foto);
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
