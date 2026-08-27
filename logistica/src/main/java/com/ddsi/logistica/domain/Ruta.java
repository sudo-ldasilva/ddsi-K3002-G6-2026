package com.ddsi.logistica.domain;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

public class Ruta {
    private UUID uuid;
    private ArrayList<Parada> paradas;
    private Camion camion;

    public Ruta(ArrayList<Parada> paradas, Camion camion) {
        this.uuid = UUID.randomUUID();
        this.paradas = paradas;
        this.camion = camion;
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public ArrayList<Parada> getParadas() {
        return paradas;
    }

    public Camion getCamion() {
        return camion;
    }
    public Direccion inicio(){
        if (paradas.isEmpty()) {return null;}
        return paradas.getFirst().getEntregas().getFirst().getDireccionDeposito();
    }
    public String crearMapa(ArmadoDeMapaStrategy algoritmo) {
        ArrayList<Direccion> direcciones = paradas.stream()
                .map(Parada::obtenerDireccion)
                .collect(Collectors.toCollection(ArrayList::new));

        return algoritmo.generarLinkMapa(direcciones.stream().map(d->d.getDireccion()).collect(Collectors.toCollection(ArrayList::new)));
    }
}
