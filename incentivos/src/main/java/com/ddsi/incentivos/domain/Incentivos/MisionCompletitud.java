package com.ddsi.incentivos.domain.Incentivos;

import java.util.ArrayList;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;

import jakarta.persistence.Entity;

@Entity
public class MisionCompletitud extends Mision {

    public MisionCompletitud() { super(); }

    public MisionCompletitud(String nombre, int cantidadNecesaria, String unidadDeMedida) {
        super(nombre, cantidadNecesaria, unidadDeMedida);
    }

    @Override
    public int getProgresoActual(Donante donante) {
        ArrayList<String> categorias = new ArrayList<>();
        for(int i = 0; i < donante.getDonaciones().size();i++){
            DonacionIndependiente donacion = donante.getDonaciones().get(i);
            if(!categorias.contains(donacion.getCategoriaBien())){
                categorias.add(donacion.getCategoriaBien());
            }
        }
        return categorias.size();
    }
}
