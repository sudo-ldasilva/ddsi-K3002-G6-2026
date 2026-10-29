package com.ddsi.incentivos.domain.Incentivos;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipoMision", discriminatorType = DiscriminatorType.STRING, length = 20)
@Table
public abstract class Mision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column
    protected String nombre;

    @Column
    protected int cantidadNecesaria;

    @Column
    protected String unidadDeMedida;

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

    public void setId(Long id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setCantidadNecesaria(int cantidadNecesaria) {
        this.cantidadNecesaria = cantidadNecesaria;
    }

    public void setUnidadDeMedida(String unidadDeMedida) {
        this.unidadDeMedida = unidadDeMedida;
    }
}
