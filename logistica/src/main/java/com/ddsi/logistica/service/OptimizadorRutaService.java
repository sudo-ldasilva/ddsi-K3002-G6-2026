package com.ddsi.logistica.service;
import com.ddsi.logistica.domain.Direccion;
import com.ddsi.logistica.dto.OptimizadaDTO;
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

    @Value("${openrouteservice.api-key}")
    private String apiKey;

    public OptimizadorRutaService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }
    public ArrayList<String> optimizar(Direccion deposito, ArrayList<Direccion> direcciones) {
        ArrayList<Map<String, Object>> jobs = new ArrayList<>();
        for (int i = 0; i < direcciones.size(); i++) {
            Direccion direccion = direcciones.get(i);
            jobs.add(Map.of("id", i, "location", List.of(direccion.getLongitud(), direccion.getLatitud())));
        }
        Map<String, Object> vehicle = new HashMap<>();
        vehicle.put("id", 1);
        vehicle.put("profile",
                "driving-car");
        vehicle.put("start", List.of(deposito.getLongitud(), deposito.getLatitud()));
        Map<String, Object> body = new HashMap<>();
        body.put("jobs", jobs);
        body.put("vehicles", List.of(vehicle));
        OptimizadaDTO response = restClient.post().uri("https://api.heigit.org/vroom/v0")
                .header("Authorization", apiKey)
                .body(body)
                .retrieve()
                .body(OptimizadaDTO.class);
        if (response == null|| response.getRoutes() == null || response.getRoutes().isEmpty()){
            throw new RuntimeException ("No se pudo optimizar la ruta");
        }
        ArrayList<Direccion> optimizadas = new ArrayList<>();
        for (OptimizadaDTO.Step step :response.getRoutes().get(0).getSteps()) {
            if ("job".equals(step.getType())) {
                optimizadas.add(direcciones.get(step.getId()));
            }
        }

        return optimizadas.stream()
                .map(Direccion::getDireccion)
                .collect(Collectors.toCollection(ArrayList::new));
    }
}