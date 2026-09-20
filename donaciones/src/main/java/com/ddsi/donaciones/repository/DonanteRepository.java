package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donante.Donante;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;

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
        Donante guardado = this.getDonanteByMail(donante.getMail());
        if(guardado == null){
            donantes.add(donante);
        } else {
            int indice = donantes.indexOf(guardado);
            donantes.set(indice, donante);
        }
    }

    public Donante eliminarDonante(String mail){
        Donante eliminado = this.getDonanteByMail(mail);
        return donantes.remove(eliminado)? eliminado : null;
    }

    public void drop(){
        donantes.clear();
    }
}
