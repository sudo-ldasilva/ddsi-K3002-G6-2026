package com.ddsi.logistica.service;
import com.ddsi.logistica.dto.PosicionDTO;
import com.ddsi.logistica.dto.ValhallaLocation;
import com.ddsi.logistica.dto.ValhallaRequest;
import com.ddsi.logistica.dto.ValhallaResponse;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.ArrayList;
import java.util.stream.Collectors;

import com.ddsi.logistica.domain.Entregas.Direccion;

@Service
public class OptimizadorRutaService {

    private final RestClient restClient;

    public OptimizadorRutaService() {
        this.restClient = RestClient.builder().baseUrl("https://valhalla1.openstreetmap.de/").build();
    }

    public ArrayList<Direccion> ordenOptimo(Direccion base, ArrayList<Direccion> destinos){
        if (base == null) throw new RuntimeException();
        if (destinos.contains(null)) throw new RuntimeException();

        ArrayList<Direccion> direcciones = new ArrayList<>();
        direcciones.add(base);
        direcciones.addAll(destinos);
        direcciones.add(base);

        // Direccion pompas = new Direccion(
        //     "Av. El Lucero 508", // Mar de las ~~Pompas~~ Pampas
        //     "Provincia de Buenos Aires",
        //     "Argentina"
        // );
        // Direccion alpargatas = new Direccion(
        //     "Av. Jacinto Peralta Ramos 1434", // Mar del plata
        //     "Provincia de Buenos Aires",
        //     "Argentina"
        // );
        // ArrayList<Direccion> mdq = new ArrayList<>();
        // mdq.add(pompas);
        // mdq.add(alpargatas);
        // new GeolocalizadorService().geolocalizarDirecciones(mdq);
        // direcciones.addAll(mdq);
        // direcciones.add(base);

        if (direcciones.size() <= 2) return direcciones;

        ValhallaRequest request = new ValhallaRequest(direcciones.stream()
                                                                 .map(d -> new PosicionDTO(d.getLatitud(), d.getLongitud()))
                                                                 .collect(Collectors.toCollection(ArrayList::new)),
                                                      "auto");

        try {
            ValhallaResponse response = restClient.post()
                .uri("/optimized_route")
                .body(request)
                .retrieve()
                .body(new ParameterizedTypeReference<ValhallaResponse>() {});

            ArrayList<Direccion> direccionesOrdenadas = new ArrayList<>();
            ArrayList<ValhallaLocation> locations = response.getTrip().getLocations();
            for(ValhallaLocation location : locations){
                Direccion dir = direcciones.get(location.getOriginal_index());
                direccionesOrdenadas.add(dir);
            }
            return direccionesOrdenadas;
        } catch (Exception e) {
            System.out.println("--- Error de Valhalla: " + e.getMessage());
            return destinos;
        }
    }
}
