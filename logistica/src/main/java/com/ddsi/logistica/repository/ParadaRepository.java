package com.ddsi.logistica.repository;

import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.logistica.domain.Rutas.Parada;


public class ParadaRepository {
    private ArrayList<Parada> bd;

    public ParadaRepository() {
        bd = new ArrayList<>();
    }

    public void agregarParada(Parada e) {
        bd.add(e);
    }

    public Parada getParada(UUID uuid) {
        return bd.stream()
                 .filter(e -> e.getUUID() == uuid)
                 .findFirst()
                 .orElse(null);
    }
}
