package com.ddsi.donaciones.service;

import com.ddsi.donaciones.dto.ContactoIncentivosDTO;
import com.ddsi.donaciones.dto.DonacionesPorUUIDDTO;
import com.ddsi.donaciones.dto.DonanteIncentivosDTO;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;

import java.util.UUID;

@Service
public class IncentivosService {

    private final RestClient restClient;

    @Value("${servicios.incentivos.direccion}")
    private String direccionBase;

    public IncentivosService() {
        this.restClient = RestClient.builder().build();
    }

    public void enviarContacto(UUID uuidDonante, ContactoIncentivosDTO contacto) {
        String endpoint = this.direccionBase + "/donantes/" + uuidDonante.toString() + "/contactos";
        System.out.println("ENDPOINT INCENTIVOS: " + endpoint);

        restClient.post()
                .uri(endpoint)
                .body(contacto)
                .retrieve()
                .toBodilessEntity();
    }

    public void eliminarContacto(Long uuidContacto){
        String endpoint = this.direccionBase + "/contactos/" + uuidContacto.toString();

        restClient.delete().uri(endpoint).retrieve().toBodilessEntity();
    }

    public void enviarDonante(DonanteIncentivosDTO donante) {
        String endpoint = this.direccionBase + "/donantes";
        System.out.println("ENDPOINT INCENTIVOS: " + endpoint);
        System.out.println("Envia donante: " + donante.getUuid());

        restClient.post()
                .uri(endpoint)
                .body(donante)
                .retrieve()
                .toBodilessEntity();
    }

    public void eliminarDonante(UUID uuidDonante){
        String endpoint = this.direccionBase + "/donantes/" + uuidDonante.toString();

        restClient.delete().uri(endpoint).retrieve().toBodilessEntity();
    }

    public void enviarDonaciones(DonacionesPorUUIDDTO dto) {
        String endpoint = this.direccionBase + "/donaciones";

        restClient.post()
                .uri(endpoint)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    public void marcarEntregada(UUID uuid) {
        String endpoint = this.direccionBase + "donaciones/entregada/" + uuid;

        restClient.patch().uri(endpoint).retrieve().toBodilessEntity();
    }
}
