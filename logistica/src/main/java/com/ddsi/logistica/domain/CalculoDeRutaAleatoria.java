package com.ddsi.logistica.domain;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class CalculoDeRutaAleatoria implements CalculoDeRutaStrategy{

    public ArrayList<Ruta> crearRuta(ArrayList<Entrega> entregasPendientes, ArrayList<Camion> camiones) {
        ArrayList<Ruta> rutas = new ArrayList<>();

        for (Camion camion : camiones) {
            ArrayList<Entrega> entregasDelCamion = new ArrayList<>();

            double pesoTotal = 0;
            double volumenTotal = 0;
            for (Entrega entrega : entregasPendientes) {
                double pesoNuevo = pesoTotal + entrega.getPeso();
                double volumenNuevo = volumenTotal + entrega.getVolumen();

                if (camion.soportaEntrega(pesoNuevo, volumenNuevo)) {
                    pesoTotal = pesoNuevo;
                    volumenTotal = volumenNuevo;

                    entregasDelCamion.add(entrega);
                    entregasPendientes.remove(entrega);
                }
            }

            if (!entregasDelCamion.isEmpty()) {
                AtomicInteger index = new AtomicInteger(0);
                ArrayList<Parada> paradas = entregasDelCamion.stream()
                                                            .collect(Collectors.groupingBy(Entrega::getDireccionEntidad))
                                                            .values()
                                                            .stream()
                                                            .map( entregas -> new Parada(index.getAndIncrement(), new ArrayList<>(entregas)))
                                                            .collect(Collectors.toCollection(ArrayList::new));

                rutas.add(new Ruta(paradas, camion));
            }
        }

        return rutas;
    }

}
