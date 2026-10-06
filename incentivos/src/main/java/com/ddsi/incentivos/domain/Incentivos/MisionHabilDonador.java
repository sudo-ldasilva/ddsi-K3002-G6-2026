package com.ddsi.incentivos.domain.Incentivos;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;

public class MisionHabilDonador extends Mision {

    public MisionHabilDonador(String nombre, int cantidadNecesaria, String unidadDeMedida) {
        super(nombre, cantidadNecesaria, unidadDeMedida);
    }

    @Override
    public int getProgresoActual(Donante donante) {
        int max = 0;
        for (int i = 0; i<donante.getDonaciones().size(); i++){
            DonacionIndependiente donacion = donante.getDonaciones().get(i);
            if(donacion.getCantidadBienes()>max){
                max = donacion.getCantidadBienes();
            }
        }
        return max;
    }
}
