package com.ddsi.logistica.service;
import com.ddsi.logistica.domain.Direccion;
import com.ddsi.logistica.dto.ValhallaLocation;
import com.ddsi.logistica.dto.ValhallaRequest;
import com.ddsi.logistica.dto.ValhallaResponse;
import com.ddsi.logistica.dto.ValhallaTrip;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OptimizadorRutaService {

    private final RestClient restClient;

    public OptimizadorRutaService() {
        this.restClient = RestClient.builder().baseUrl("https://valhalla1.openstreetmap.de/").build();
    }

    public ArrayList<Direccion> ordenOptimo(ArrayList<Direccion> direcciones){
        ValhallaRequest request = new ValhallaRequest(direcciones.stream().map(d->d.toDTO()).collect(Collectors.toCollection(ArrayList::new)), "auto");

        ValhallaResponse response = restClient.post().uri("/optimized_route").body(request).retrieve().body(ValhallaResponse.class);

        ArrayList<Direccion> direccionesOrdenadas = new ArrayList<>();
        ArrayList<ValhallaLocation> locations = response.getTrip().getLocations();
        for(ValhallaLocation location : locations){
            direccionesOrdenadas.add(direcciones.get(location.getOriginal_index()));
        }

        return direccionesOrdenadas;
    }
}