package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.donaciones.dto.EntidadBeneficiariaDTO;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.errors.EntidadBeneficiariaNotFoundException;
import com.ddsi.donaciones.errors.EntidadBeneficiariaYaExisteException;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;

public class GestorEntidadesBeneficiarias {
    private static GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias = null;
    private ArrayList<EntidadBeneficiaria> entidadesBeneficiarias;

    //Constructor
    private GestorEntidadesBeneficiarias() {
        this.entidadesBeneficiarias = new ArrayList<EntidadBeneficiaria>();
    }

    //Singleton
    public static GestorEntidadesBeneficiarias getInstance(){
        if(gestorEntidadesBeneficiarias == null){
            gestorEntidadesBeneficiarias = new GestorEntidadesBeneficiarias();
        }

        return gestorEntidadesBeneficiarias;
    }

    //CRUD
    public ArrayList<EntidadBeneficiaria> getEntidadesBeneficiarias() {
        return entidadesBeneficiarias;
    }

    public EntidadBeneficiaria getEntidad(String telefono) throws EntidadBeneficiariaNotFoundException {
        for (int i = 0; i < entidadesBeneficiarias.size(); i++) {
            if (entidadesBeneficiarias.get(i).getTelefono().equals(telefono)){
                return entidadesBeneficiarias.get(i);
            }
        }
        throw new EntidadBeneficiariaNotFoundException();
    }

    public EntidadBeneficiaria eliminarEntidad(String telefono) throws EntidadBeneficiariaNotFoundException {
        for (int i = 0; i < entidadesBeneficiarias.size(); i++) {
            if (entidadesBeneficiarias.get(i).getTelefono().equals(telefono)) {
                return entidadesBeneficiarias.remove(i);
            }
        }
        throw new EntidadBeneficiariaNotFoundException();
    }

    public void agregarEntidadBeneficiaria(EntidadBeneficiariaDTO ebDto) throws EntidadBeneficiariaYaExisteException {
        // Verificar que no haya otra Entidad Beneficiaria con el mismo telefono
        if (entidadesBeneficiarias.stream().anyMatch(eb -> eb.getTelefono().equals(ebDto.getTelefono()))) {
            throw new EntidadBeneficiariaYaExisteException();
        }

        agregarEntidadBeneficiaria(new EntidadBeneficiaria(ebDto));
    }

    public void agregarEntidadBeneficiaria(EntidadBeneficiaria entidadBeneficiaria){
        this.entidadesBeneficiarias.add(entidadBeneficiaria);
    }

    public CampaniaNecesidad obtenerCampaniaDeNecesidad(UUID id) throws NecesidadNotFoundException{
        for (int i = 0; i < entidadesBeneficiarias.size(); i++) {
            for (int j = 0; j < entidadesBeneficiarias.get(i).getNecesidades().size(); j++) {
                if(entidadesBeneficiarias.get(i).getNecesidades().get(j).getUuid().equals(id)){
                    return entidadesBeneficiarias.get(i).getNecesidades().get(j);
                }
            }
        }
        throw new NecesidadNotFoundException();
    }

    public void reiniciarContadoresDeDonaciones(){
        entidadesBeneficiarias.forEach(e->e.setCantidadDeDonacionesDelCuatrimestre(0));
    }

    public void dropEntidadesBeneficiarias() {
        entidadesBeneficiarias = new ArrayList<>();
    }
}
