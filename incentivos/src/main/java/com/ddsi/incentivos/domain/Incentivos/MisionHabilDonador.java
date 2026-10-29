package com.ddsi.incentivos.domain.Incentivos;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("HabilDonador")
public class MisionHabilDonador extends Mision {

    public MisionHabilDonador() { super(); }

    public MisionHabilDonador(String nombre, int cantidadNecesaria, String unidadDeMedida) {
        super(nombre, cantidadNecesaria, unidadDeMedida);
    }

    @Override
    public int calcularProgreso(Donante donante, DonacionIndependiente donacion) {
        return Math.max(donante.getProgresoActual(), donacion.getCantidadBienes());
    }
}
