package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donante.Donante;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class DonacionRepository {
    private ArrayList<Donacion> donaciones;

    public DonacionRepository(ArrayList<Donacion> donaciones) {
        this.donaciones = donaciones;
    }

    public ArrayList<Donacion> getDonaciones() {
        return donaciones;
    }

    public Donacion getDonacionByUUID(UUID uuid) {
        return donaciones.stream().filter(d -> d.getUUID().equals(uuid)).findFirst().orElse(null);
    }

    public void guardarDonacion(Donacion donacion) {
        Donacion guardada = this.getDonacionByUUID(donacion.getUUID());
        if (guardada == null) {
            donaciones.add(donacion);
        } else {
            int indice = this.donaciones.indexOf(guardada);
            donaciones.set(indice, donacion);
        }
    }

    public Donacion eliminarDonacion(UUID uuid) {
        Donacion eliminada = this.getDonacionByUUID(uuid);
        return donaciones.remove(eliminada)?  eliminada : null;
    }

    public ArrayList<Donacion> getDonacionesByDonante(String donante) {
        return donaciones.stream().filter(d -> d.getDonante().getMail().equals(donante)).collect(Collectors.toCollection(ArrayList::new));
    }

    public void drop(){
        donaciones.clear();
    }
}
