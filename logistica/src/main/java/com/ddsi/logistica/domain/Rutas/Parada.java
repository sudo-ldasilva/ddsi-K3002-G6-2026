package com.ddsi.logistica.domain.Rutas;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.Entrega;

@Document(collection = "paradas")
public class Parada {
    @Id
    private UUID uuid;

    @DBRef
    private List<Entrega> entregas;

    @DBRef
    private Direccion direccion;

    @DBRef
    private Ruta ruta;

    private boolean visitada;

    private LocalDateTime fechaVisita;

    public Parada() { }

    public Parada(List<Entrega> entregas, Direccion direccion, Ruta ruta) {
        this.uuid = UUID.randomUUID();
        this.entregas = entregas;
        this.direccion = direccion;
        this.ruta = ruta;
        this.visitada = false;
        this.fechaVisita = null;
    }

    @JsonProperty("uuid")
    public UUID getUuid() {
        return this.uuid;
    }

    public void setRuta(Ruta ruta) {
        this.ruta = ruta;
    }

    public Ruta getRuta() {
        return this.ruta;
    }

    public List<Entrega> getEntregas() {
        return entregas;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
    }

    public boolean isVisitada() {
        return visitada;
    }

    public LocalDateTime getFechaVisita() {
        return fechaVisita;
    }

    public boolean esDeposito() {
        return entregas == null || entregas.isEmpty();
    }

    /**
     * El chofer informó que no pasó por la parada: queda resuelta (se sigue con la próxima) pero sin fecha de
     * visita, que es lo que la distingue de una parada a la que sí llegó.
     */
    public void registrarOmision() {
        this.visitada = true;
        this.fechaVisita = null;
    }

    public boolean isOmitida() {
        return visitada && fechaVisita == null;
    }

    public void registrarVisita(LocalDateTime momento) {
        this.visitada = true;
        this.fechaVisita = momento;
    }
}