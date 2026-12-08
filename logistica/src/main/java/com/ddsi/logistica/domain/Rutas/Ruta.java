package com.ddsi.logistica.domain.Rutas;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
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

    private LocalDate fecha;

    public Ruta() { }

    public Ruta(List<Parada> paradas, Camion camion, LocalDate fecha) {
        this.uuid = UUID.randomUUID();
        this.paradas = paradas;
        this.camion = camion;
        this.fecha = fecha;
    }

    public LocalDate getFecha() {
        return this.fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    @JsonProperty("uuid")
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
    public String crearMapa() {
        List<Direccion> direcciones = paradas.stream()
                                             // .sorted((p1, p2) -> Integer.compare(p1.getNroOrden(), p2.getNroOrden()))
                                             .map(Parada::getDireccion)
                                             .toList();

        return ArmadoDeMapa.generarLinkMapa(new ArrayList<>(direcciones));
    }
}
