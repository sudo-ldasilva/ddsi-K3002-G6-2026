package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Donante.Donante;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public class DonanteRepository {
    private ArrayList<Donante> donantes;

    public DonanteRepository() {
        this.donantes = new ArrayList<>();
    }

    public ArrayList<Donante> getDonantes() {
        return donantes;
    }

    public Donante getDonante(String mail) {
        return donantes.stream().filter(d -> d.getMail().equals(mail)).findFirst().orElse(null);
    }

    public void guardarDonante(Donante donante) {
        donantes.add(donante);
    }

    public Donante borrarDonante(String mail) {
        Donante eliminado = getDonante(mail);
        return donantes.remove(eliminado)? eliminado : null;
    }
}
