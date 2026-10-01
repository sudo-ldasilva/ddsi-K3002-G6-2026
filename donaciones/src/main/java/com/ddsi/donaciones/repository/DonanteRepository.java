package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donante.Donante;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public class DonanteRepository {
    private ArrayList<Donante> donantes;

    public DonanteRepository(){
        donantes = new ArrayList<>();
    }

    public ArrayList<Donante> getDonantes(){
        return donantes;
    }

    public Donante getDonanteByMail(String mail){
        return donantes.stream().filter(d -> d.getMail().equals(mail)).findFirst().orElse(null);
    }

    public void guardarDonante(Donante donante){
        donantes.add(donante);
    }

    public Donante eliminarDonante(String mail){
        Donante eliminado = this.getDonanteByMail(mail);
        return donantes.remove(eliminado)? eliminado : null;
    }

    public void drop(){
        donantes.clear();
    }
}
