package com.ddsi.incentivos.domain.Incentivos;

import com.ddsi.incentivos.domain.Donante.Donante;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table
public abstract class Mision {
    @Id
    private String nombre;

    @Column
    private int cantidadNecesaria;

    @Column
    private String unidadDeMedida;

    protected Mision() { }

    protected Mision(String nombre, int cantidadNecesaria, String unidadDeMedida) {
        this.nombre = nombre;
        this.cantidadNecesaria = cantidadNecesaria;
        this.unidadDeMedida = unidadDeMedida;
    }

    public Insignia misionCumplida(Donante donante) {
        if (getProgresoActual(donante) == cantidadNecesaria){
            return new Insignia(LocalDate.now(), this);
        }
        return null;
    }

    public int getCantidadNecesaria() {
        return cantidadNecesaria;
    }

    public String getUnidadDeMedida() {
        return unidadDeMedida;
    }

    public abstract int getProgresoActual(Donante donante);

    public String getNombre() {
        return this.nombre;
    }
}
