package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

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
        donaciones.add(donacion);
    }

    public DonacionIndependiente eliminarDonacionIndependiente(UUID uuid) {
        DonacionIndependiente eliminada = this.getDonacionIndependienteByUUID(uuid);
        return donaciones.remove(eliminada)? eliminada : null;
    }

    public ArrayList<DonacionIndependiente> getDonacionesAsignadas() {
        return donaciones.stream().filter(d -> d.getEstadoActual().getEstado().equals(EstadoDeDonacion.ASIGNACION_REALIZADA)).collect(Collectors.toCollection(ArrayList::new));
    }

    public void drop(){
        donaciones.clear();
    }
}
