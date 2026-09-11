package com.ddsi.incentivos.domain.Incentivos;

import java.util.ArrayList;

import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.dto.DonacionIndependienteDTO;
import com.ddsi.incentivos.errors.MisionNotFoundException;

public class Categoria {
    private String nombre;
    private ArrayList<Mision> misionesACompletar;
    private Categoria categoriaSiguiente;

    public Categoria(String nombre, ArrayList<Mision> misionesACompletar, Categoria categoriaSiguiente) {
        this.nombre = nombre;
        this.misionesACompletar = misionesACompletar;
        this.categoriaSiguiente = categoriaSiguiente;
    }

    public boolean puedePasarASiguienteCategoria(Donante donante, ArrayList<DonacionIndependienteDTO> donaciones) {
        return misionesACompletar.stream().allMatch( m -> m.misionCumplida(donante, donaciones) != null) && categoriaSiguiente != null;
    }

    public Mision getMision(int indice) throws MisionNotFoundException {
        if (indice < 0 || indice >= misionesACompletar.size()) throw new MisionNotFoundException();
        return misionesACompletar.get(indice);
    }

    public Categoria getSiguiente() {
        return categoriaSiguiente;
    }

    public String getNombre() {
        return this.nombre;
    }
}
