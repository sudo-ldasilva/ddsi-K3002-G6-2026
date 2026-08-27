package com.ddsi.logistica.service;

import com.ddsi.logistica.domain.*;
import com.ddsi.logistica.service.*;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Primary
@Service
public class CalculoDeRutaAleatoria implements CalculoDeRutaStrategy {
    @Override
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
                }
            }

            for (Entrega entregaCamion : entregasDelCamion) {
                entregasPendientes.remove(entregaCamion);
            }
            System.out.println("ACA LLEGA EN EL ARMADO DE LA RUTA"); // TODO Borrar

            if(!entregasDelCamion.isEmpty()) {
                OptimizadorRutaService optimizador = new OptimizadorRutaService();
                System.out.println("Entregas size: " + entregasDelCamion.size()); // TODO Borrar
                ArrayList<Direccion> direccionesOptimas = optimizador.ordenOptimo(
                        entregasDelCamion.stream()
                                         .map(e -> e.getDireccionEntidad())
                                         .distinct()
                                         .collect(Collectors.toCollection(ArrayList::new))
                );

                System.out.println("Direcciones optimas size: " + direccionesOptimas.size()); // TODO Borrar

                AtomicInteger index = new AtomicInteger(0);
                ArrayList<Parada> paradas = direccionesOptimas.stream()
                    .map(d -> new Parada(
                                  index.getAndIncrement(),
                                  entregasDelCamion.stream()
                                                    .filter(e -> {
                                                        System.out.println(e.getDireccionEntidad().getDireccion() + " =?= " + d.getDireccion() + ". Equals: " + e.getDireccionEntidad().equals(d)); // TODO Borrar
                                                        return e.getDireccionEntidad().equals(d);
                                                    })
                                                    .collect(Collectors.toCollection(ArrayList::new))
                              )
                    )
                    .collect(Collectors.toCollection(ArrayList::new));
                rutas.add(new Ruta(paradas, camion));
            }

        }

        return rutas;
    }

}
