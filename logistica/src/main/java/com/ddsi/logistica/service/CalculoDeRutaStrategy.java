package com.ddsi.logistica.service;

import java.util.List;

import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Entrega;

public interface CalculoDeRutaStrategy {

    public List<Ruta> crearRuta(List<Entrega> entregasPendientes, List<Camion> camiones);

}
