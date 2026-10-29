package com.ddsi.incentivos.domain.Incentivos;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("DonacionExitosa")
public class MisionDonacionExitosa extends Mision {

    public MisionDonacionExitosa() { super(); }

    public MisionDonacionExitosa(String nombre, int cantidadNecesaria, String unidadDeMedida) {
        super(nombre, cantidadNecesaria, unidadDeMedida);
    }

    // Solo aportan las donaciones que fueron recibidas exitosamente por la entidad beneficiaria
    @Override
    public int calcularProgreso(Donante donante, DonacionIndependiente donacion) {
        if (!donacion.getEntregada()) return donante.getProgresoActual();
        return donante.getProgresoActual() + 1;
    }
}
