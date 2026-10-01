package com.ddsi.logistica.repository;

import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.logistica.domain.Entregas.Entrega;

public class EntregaRepository {
    private ArrayList<Entrega> bd;

    public EntregaRepository() {
        bd = new ArrayList<>();
    }

    public void agregarEntrega(Entrega e) {
        bd.add(e);
    }

    public Entrega getEntrega(UUID uuid) {
        return bd.stream()
                 .filter(e -> e.getUUID() == uuid)
                 .findFirst()
                 .orElse(null);
    }
}
