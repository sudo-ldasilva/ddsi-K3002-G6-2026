package com.ddsi.logistica.repository;

import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.logistica.domain.Rutas.Ruta;

public class RutaRepository {
    private ArrayList<Ruta> bd;

    public RutaRepository() {
        bd = new ArrayList<>();
    }

    public void agregarRuta(Ruta e) {
        bd.add(e);
    }

    public Ruta getRuta(UUID uuid) {
        return bd.stream()
                 .filter(e -> e.getUUID() == uuid)
                 .findFirst()
                 .orElse(null);
    }
}
