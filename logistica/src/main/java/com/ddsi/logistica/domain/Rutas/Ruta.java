package com.ddsi.logistica.domain.Rutas;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;

public class Ruta {
    @Id
    private UUID uuid;

    private List<Parada> paradas;

    @DBRef
    private Camion camion;

    public Ruta() { }

    public Ruta(List<Parada> paradas, Camion camion) {
        this.uuid = UUID.randomUUID();
        this.paradas = paradas;
        this.camion = camion;
    }

    public UUID getUUID() {
        return this.uuid;
    }

    public List<Parada> getParadas() {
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
        List<String> direcciones = paradas.stream()
                // .sorted((p1, p2) -> Integer.compare(p1.getNroOrden(), p2.getNroOrden()))
                .map(Parada::getDireccion)
                .map(Direccion::getDireccion)
                .toList();

        return algoritmo.generarLinkMapa(new ArrayList<>(direcciones));
    }
}
