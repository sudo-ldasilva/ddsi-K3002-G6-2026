package com.ddsi.logistica.domain;

import java.util.ArrayList;

public interface CalculoDeRutaStrategy {

    public ArrayList<Ruta> crearRuta(ArrayList<Entrega> entregasPendientes, ArrayList<Camion> camiones);

}
