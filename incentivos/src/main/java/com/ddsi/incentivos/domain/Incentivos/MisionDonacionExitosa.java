package com.ddsi.incentivos.domain.Incentivos;

import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.dto.DonacionIndependienteDTO;
import java.util.ArrayList;

public class MisionDonacionExitosa extends Mision {

    public MisionDonacionExitosa(String nombre, int cantidadNecesaria, String unidadDeMedida) {
        super(nombre, cantidadNecesaria, unidadDeMedida);
    }

    @Override
    public int getProgresoActual(Donante donante, ArrayList<DonacionIndependienteDTO> donaciones) {
        int recibidas = 0;
        for (int i = 0; i < donaciones.size(); i++){
            DonacionIndependienteDTO donacion = donaciones.get(i);
            if (donacion.getEstadoActual() == EstadoDonacion.ASIGNACION_REALIZADA) {
                recibidas++;
            }
        }
        return recibidas;
    }
}
