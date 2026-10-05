package com.ddsi.logistica.domain.Rutas;

import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table
public class Ruta {
    @Id
    private UUID uuid;

    @OneToMany
    private ArrayList<Parada> paradas;

    @ManyToOne
    private Camion camion;

    public Ruta() { }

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
        ArrayList<String> direcciones = paradas.stream()
                .map(Parada::getDireccion)
                .map(Direccion::getDireccion)
                .collect(Collectors.toCollection(ArrayList::new));

        return algoritmo.generarLinkMapa(direcciones);
    }
}
