package com.ddsi.incentivos.domain.Incentivos;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table
public abstract class Mision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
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

    public Long getId() {
        return this.id;
    }

    public Insignia misionCumplida(Donante donante) {
        if (donante.getProgresoActual() >= cantidadNecesaria){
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

    // Progreso del donante luego de la donacion que disparo la evaluacion, a partir del progreso ya guardado
    public abstract int calcularProgreso(Donante donante, DonacionIndependiente donacion);

    public String getNombre() {
        return this.nombre;
    }
}
