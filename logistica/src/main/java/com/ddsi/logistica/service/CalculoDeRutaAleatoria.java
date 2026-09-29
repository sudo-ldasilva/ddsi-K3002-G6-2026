package com.ddsi.logistica.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;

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

            if(!entregasDelCamion.isEmpty()) {
                OptimizadorRutaService optimizador = new OptimizadorRutaService();
                ArrayList<Direccion> direccionesOptimas = optimizador.ordenOptimo(
                        entregasDelCamion.getFirst() // Todas comparten el mismo deposito
                                         .getDireccionDeposito(),
                        entregasDelCamion.stream()
                                         .map(e -> e.getDireccionEntidad())
                                         .distinct()
                                         .collect(Collectors.toCollection(ArrayList::new))
                );

                AtomicInteger index = new AtomicInteger(0);
                ArrayList<Parada> paradas = direccionesOptimas.stream()
                    .map(d -> new Parada(
                                  index.getAndIncrement(),
                                  entregasDelCamion.stream()
                                                    .filter(e -> e.getDireccionEntidad().equals(d))
                                                    .collect(Collectors.toCollection(ArrayList::new)),
                                  d,
                                  null
                              )
                    )
                    .collect(Collectors.toCollection(ArrayList::new));

                Ruta ruta = new Ruta(paradas, camion);

                for (Parada parada : paradas) {
                    parada.setRuta(ruta);
                }

                rutas.add(ruta);
            }

        }

        return rutas;
    }

}
