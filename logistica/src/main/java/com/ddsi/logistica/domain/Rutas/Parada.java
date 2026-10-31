package com.ddsi.logistica.domain.Rutas;

import java.time.LocalDate;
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

    private boolean visitada;

    @DBRef
    private Ruta ruta;

    LocalDate tiempoLlegada;

    public Parada() { }

    public Parada(List<Entrega> entregas, Direccion direccion, Ruta ruta) {
        this.uuid = UUID.randomUUID();
        this.entregas = entregas;
        this.visitada = false;
        this.direccion = direccion;
        this.ruta = ruta;
        this.tiempoLlegada = null;
    }

    public UUID getUUID() {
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

    public boolean getVisitada() {
        return visitada;
    }

    public void setVisitada(boolean visitada) {
        this.visitada = visitada;
    }
}
