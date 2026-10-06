package com.ddsi.incentivos.domain.Incentivos;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;

public class MisionDonacionExitosa extends Mision {

    public MisionDonacionExitosa(String nombre, int cantidadNecesaria, String unidadDeMedida) {
        super(nombre, cantidadNecesaria, unidadDeMedida);
    }

    @Override
    public int getProgresoActual(Donante donante) {
        int recibidas = 0;
        for (int i = 0; i < donante.getDonaciones().size(); i++){
            DonacionIndependiente donacion = donante.getDonaciones().get(i);
            if (donacion.getEstadoActual() == EstadoDonacion.ASIGNACION_REALIZADA) {
                recibidas++;
            }
        }
        return recibidas;
    }
}
