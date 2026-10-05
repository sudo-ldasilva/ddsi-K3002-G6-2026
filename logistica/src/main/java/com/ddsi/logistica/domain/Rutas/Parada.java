package com.ddsi.logistica.domain.Rutas;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.Entrega;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table
public class Parada {
    @Id
    private UUID uuid;

    @Column
    private int nroOrden;

    @OneToOne
    private ArrayList<Entrega> entregas;

    @ManyToOne
    private Direccion direccion;

    @Column
    private boolean visitada;

    @ManyToOne
    private Ruta ruta;

    @Column
    LocalDate tiempoLlegada;
    // TODO Implementar tiempo de llegada

    public Parada() { }

    public Parada(int nroOrden, ArrayList<Entrega> entregas, Direccion direccion, Ruta ruta) {
        this.uuid = UUID.randomUUID();
        this.nroOrden = nroOrden;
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

    public int getNroOrden() {
        return nroOrden;
    }

    public ArrayList<Entrega> getEntregas() {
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
