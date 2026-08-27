package com.ddsi.logistica.domain;

import java.util.ArrayList;

public class Parada {
    private int nroOrden;
    private ArrayList<Entrega> entregas;
    private boolean visitada;

    public Parada(int nroOrden, ArrayList<Entrega> entregas) {
        this.nroOrden = nroOrden;
        this.entregas = entregas;
        this.visitada = false;
    }

    public int getNroOrden() {
        return nroOrden;
    }

    public ArrayList<Entrega> getEntregas() {
        return entregas;
    }

    public Direccion obtenerDireccion() {
        if (entregas.isEmpty()) return null;

        return entregas.getFirst().getDireccionEntidad();
    }

    public boolean getVisitada() {
        return visitada;
    }

    public void setVisitada(boolean visitada) {
        this.visitada = visitada;
    }
}
