package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Incentivos.Mision;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public class MisionRepository {

    private ArrayList<Mision> misiones;

    public MisionRepository() {
        this.misiones = new ArrayList<>();
    }

    public ArrayList<Mision> getMisiones() {
        return misiones;
    }

    public Mision getMision(String nombre) {
        return misiones.stream().filter(m -> m.getNombre().equals(nombre)).findFirst().orElse(null);
    }

    public void guardarMision(Mision mision) {
        this.misiones.add(mision);
    }

    public Mision eliminarMision(String nombre) {
        Mision eliminada = this.getMision(nombre);
        return misiones.remove(eliminada)?  eliminada : null;
    }
}
