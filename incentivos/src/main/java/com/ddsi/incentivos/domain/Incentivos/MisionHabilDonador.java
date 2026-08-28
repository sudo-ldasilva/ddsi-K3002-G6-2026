package com.ddsi.incentivos.domain.Incentivos;

import java.util.ArrayList;
import com.ddsi.incentivos.dto.DonacionIndependienteDTO;
import com.ddsi.incentivos.domain.Donante.Donante;

public class MisionHabilDonador extends Mision {

    public MisionHabilDonador(String nombre, int cantidadNecesaria, String unidadDeMedida) {
        super(nombre, cantidadNecesaria, unidadDeMedida);
    }

    @Override
    public int getProgresoActual(Donante donante, ArrayList<DonacionIndependienteDTO> donaciones) {
        int max = 0;
        for (int i = 0; i<donaciones.size(); i++){
            DonacionIndependienteDTO donacion = donaciones.get(i);
            if(donacion.getCantidadBienes()>max){
                max = donacion.getCantidadBienes();
            }
        }
        return max;
    }
}
