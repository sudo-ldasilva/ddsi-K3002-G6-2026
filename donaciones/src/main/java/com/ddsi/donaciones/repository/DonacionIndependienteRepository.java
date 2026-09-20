package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.UUID;

@Repository
public class DonacionIndependienteRepository {

    private ArrayList<DonacionIndependiente> donaciones;

    public DonacionIndependienteRepository(ArrayList<DonacionIndependiente> donaciones) {
        this.donaciones = donaciones;
    }

    public ArrayList<DonacionIndependiente> getDonacionesIndependientes() {
        return donaciones;
    }

    public DonacionIndependiente getDonacionIndependienteByUUID(UUID uuid) {
        return donaciones.stream().filter(d -> d.getUUID().equals(uuid)).findFirst().orElse(null);
    }

    public void guardarDonacionIndependiente(DonacionIndependiente donacion) {
        DonacionIndependiente guardada = this.getDonacionIndependienteByUUID(donacion.getUUID());
        if (guardada == null) {
            donaciones.add(donacion);
        } else {
            int indice = donaciones.indexOf(donacion);
            donaciones.set(indice, donacion);
        }
    }

    public DonacionIndependiente eliminarDonacionIndependiente(UUID uuid) {
        DonacionIndependiente eliminada = this.getDonacionIndependienteByUUID(uuid);
        return donaciones.remove(eliminada)? eliminada : null;
    }

    public void drop(){
        donaciones.clear();
    }
}
