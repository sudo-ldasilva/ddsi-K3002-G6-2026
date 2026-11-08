package com.ddsi.logistica.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.ddsi.logistica.domain.Camion.Camion;
import com.ddsi.logistica.domain.Entregas.Direccion;
import com.ddsi.logistica.domain.Entregas.Entrega;
import com.ddsi.logistica.domain.Rutas.Parada;
import com.ddsi.logistica.domain.Rutas.Ruta;
import com.ddsi.logistica.repository.CamionRepository;
import com.ddsi.logistica.repository.EntregaRepository;
import com.ddsi.logistica.repository.ParadaRepository;
import com.ddsi.logistica.repository.RutaRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Primary
@Service
public class ArmadorDeRuta {

    private final OptimizadorRutaService optimizador;
    private final ParadaRepository paradaRepository;
    private final RutaRepository rutaRepository;
    private final EntregaRepository entregaRepository;
    private final CamionRepository camionRepository;

    public ArmadorDeRuta(OptimizadorRutaService optimizador, ParadaRepository paradaRepository, RutaRepository rutaRepository, EntregaRepository entregaRepository, CamionRepository camionRepository) {
        this.optimizador = optimizador;
        this.paradaRepository = paradaRepository;
        this.rutaRepository = rutaRepository;
        this.entregaRepository = entregaRepository;
        this.camionRepository = camionRepository;
    }

    public List<Ruta> crearRuta(List<Entrega> entregasPendientes, List<Camion> camiones) {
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
                                entregaRepository.save(e);
                            }

                            return parada;
                        })
                        .collect(Collectors.toCollection(ArrayList::new));

                Ruta ruta = new Ruta(paradas, camion, LocalDate.now());
                camion.setDisponible(false);
                camionRepository.save(camion);

                for (Parada parada : paradas) {
                    parada.setRuta(ruta);
                    paradaRepository.save(parada);
                }

                rutas.add(ruta);
                rutaRepository.save(ruta);
            }
        }

        return rutas;
    }

}
