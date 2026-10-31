package com.ddsi.logistica.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Primary
@Service
public class CalculoDeRutaAleatoria implements CalculoDeRutaStrategy {
    @Override
    public List<Ruta> crearRuta(List<Entrega> entregasPendientes, List<Camion> camiones) {
        ArrayList<Ruta> rutas = new ArrayList<>();

        System.out.println("Entregas: " + entregasPendientes.size());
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
                System.out.println("SOPORTA P: " + pesoTotal + " ; V: " + volumenTotal);
            }

            for (Entrega entregaCamion : entregasDelCamion) {
                entregasPendientes.remove(entregaCamion);
            }

            System.out.println("ENVIANDO: " + entregasDelCamion.size());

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

                ArrayList<Parada> paradas = direccionesOptimas.stream()
                    // .skip(1) // Elimina la primera dirección que sería el depósito
                    // .limit(direccionesOptimas.size()-2) // Elimina la ultima dirección que sería el depósito
                    .map(d -> {
                        ArrayList<Entrega> entregasDeLaParada = entregasDelCamion.stream()
                                                                                 .filter(e -> e.getDireccionEntidad().equals(d))
                                                                                 .collect(Collectors.toCollection(ArrayList::new));
                        Parada parada = new Parada(
                            entregasDeLaParada,
                            d,
                            null
                        );

                        for (Entrega e : entregasDeLaParada) {
                            System.out.println("Entrega " + e.getUUID() + " se le setea la parada " + parada.getUUID());
                            e.setParada(parada);
                        }

                        return parada;
                    })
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
