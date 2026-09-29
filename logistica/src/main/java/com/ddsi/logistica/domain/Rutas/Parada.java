package com.ddsi.logistica.domain.Rutas;

import java.util.ArrayList;

import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.Entrega;

public class Parada {
    private int nroOrden;
    private ArrayList<Entrega> entregas;
    private Direccion direccion;
    private boolean visitada;
    private Ruta ruta;

    public Parada(int nroOrden, ArrayList<Entrega> entregas, Direccion direccion, Ruta ruta) {
        this.nroOrden = nroOrden;
        this.entregas = entregas;
        this.visitada = false;
        this.direccion = direccion;
        this.ruta = ruta;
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
