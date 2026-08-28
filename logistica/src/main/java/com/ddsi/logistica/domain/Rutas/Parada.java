package com.ddsi.logistica.domain.Rutas;

import java.util.ArrayList;

import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.Entrega;

public class Parada {
    private int nroOrden;
    private ArrayList<Entrega> entregas;
    private Direccion direccion;
    private boolean visitada;

    public Parada(int nroOrden, ArrayList<Entrega> entregas, Direccion direccion) {
        this.nroOrden = nroOrden;
        this.entregas = entregas;
        this.visitada = false;
        this.direccion = direccion;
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
