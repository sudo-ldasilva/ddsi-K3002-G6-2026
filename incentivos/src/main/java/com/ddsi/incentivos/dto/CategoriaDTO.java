package com.ddsi.incentivos.dto;

import java.util.List;

import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.errors.MisionNotFoundException;

public class CategoriaDTO {
    private Long id;
    private String nombre;
    private List<Mision> misionesACompletar;
    private Long categoriaSiguiente;

    public CategoriaDTO() { }
    public CategoriaDTO(String nombre, List<Mision> misionesACompletar, Long categoriaSiguiente) {
        this.nombre = nombre;
        this.misionesACompletar = misionesACompletar;
        this.categoriaSiguiente = categoriaSiguiente;
    }

    public Long getID() {
        return this.id;
    }

    // Las misiones se completan en orden, asi que se puede pasar de categoria una vez completada la ultima
    public boolean puedePasarASiguienteCategoria(Donante donante) {
        return donante.getIndiceMisionActual() >= misionesACompletar.size() && categoriaSiguiente != null;
    }

    public boolean tieneMision(int indice) {
        return indice >= 0 && indice < misionesACompletar.size();
    }

    public Mision getMision(int indice) throws MisionNotFoundException {
        if (!tieneMision(indice)) throw new MisionNotFoundException();
        return misionesACompletar.get(indice);
    }

    public Long getSiguiente() {
        return categoriaSiguiente;
    }

    public String getNombre() {
        return this.nombre;
    }
}
