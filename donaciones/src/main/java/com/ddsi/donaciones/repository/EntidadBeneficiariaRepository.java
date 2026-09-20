package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public class EntidadBeneficiariaRepository {

    private ArrayList<EntidadBeneficiaria> entidadesBeneficiarias;

    public EntidadBeneficiariaRepository(ArrayList<EntidadBeneficiaria> entidadesBeneficiarias) {
        this.entidadesBeneficiarias = entidadesBeneficiarias;
    }

    public ArrayList<EntidadBeneficiaria> getEntidadesBeneficiarias() {
        return entidadesBeneficiarias;
    }

    public EntidadBeneficiaria getEntidadBeneficiariaByTelefono(String telefono){
        return entidadesBeneficiarias.stream().filter(eb -> eb.getTelefono().equals(telefono)).findFirst().orElse(null);
    }

    public void guardarEntidadBeneficiaria(EntidadBeneficiaria entidadBeneficiaria) {
        EntidadBeneficiaria guardada = this.getEntidadBeneficiariaByTelefono(entidadBeneficiaria.getTelefono());
        if (guardada == null) {
            entidadesBeneficiarias.add(entidadBeneficiaria);
        } else {
            int indice = entidadesBeneficiarias.indexOf(entidadBeneficiaria);
            entidadesBeneficiarias.set(indice, entidadBeneficiaria);
        }
    }

    public EntidadBeneficiaria eliminarEntidadBeneficiaria(String telefono) {
        EntidadBeneficiaria eliminada = this.getEntidadBeneficiariaByTelefono(telefono);
        return entidadesBeneficiarias.remove(eliminada)? eliminada : null;
    }

    public void drop(){
        entidadesBeneficiarias.clear();
    }
}
