package com.ddsi.logistica.service;

import java.util.ArrayList;

import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Entrega;

public interface CalculoDeRutaStrategy {

    public ArrayList<Ruta> crearRuta(ArrayList<Entrega> entregasPendientes, ArrayList<Camion> camiones);

}
