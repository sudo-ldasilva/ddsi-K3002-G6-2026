package com.ddsi.donaciones.service;

import com.ddsi.donaciones.dto.ContactoIncentivosDTO;
import com.ddsi.donaciones.dto.DonacionesPorUUIDDTO;
import com.ddsi.donaciones.dto.DonanteIncentivosDTO;
import com.ddsi.donaciones.dto.DonanteIncentivosPutDTO;
import com.ddsi.donaciones.errors.ErrorConexionConIncentivosException;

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

        // System.out.println("ENDPOINT INCENTIVOS: " + endpoint);

        try {
            restClient.post()
                    .uri(endpoint)
                    .body(contacto)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            throw new ErrorConexionConIncentivosException();
        }
    }

    public void eliminarContacto(Long uuidContacto){
        String endpoint = this.direccionBase + "/contactos/" + uuidContacto.toString();

        try {
            restClient.delete().uri(endpoint).retrieve().toBodilessEntity();
        } catch (Exception e) {
            throw new ErrorConexionConIncentivosException();
        }
    }

    public void enviarDonante(DonanteIncentivosDTO donante) {
        String endpoint = this.direccionBase + "/donantes";

        // System.out.println("ENDPOINT INCENTIVOS: " + endpoint);
        // System.out.println("Envia donante: " + donante.getUuid());

        try {
            restClient.post()
                    .uri(endpoint)
                    .body(donante)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            throw new ErrorConexionConIncentivosException();
        }
    }

    public void actualizarDonante(UUID uuid, DonanteIncentivosPutDTO dto) {
        String endpoint = this.direccionBase + "/donantes/" + uuid;

        // System.out.println("ENDPOINT INCENTIVOS: " + endpoint);
        // System.out.println("Actualiza donante: " + uuid);

        try {
            restClient.put()
                      .uri(endpoint)
                      .body(dto)
                      .retrieve()
                      .toBodilessEntity();
        } catch (Exception e) {
            throw new ErrorConexionConIncentivosException();
        }
    }

    public void eliminarDonante(UUID uuidDonante){
        String endpoint = this.direccionBase + "/donantes/" + uuidDonante.toString();

        try {
            restClient.delete().uri(endpoint).retrieve().toBodilessEntity();
        } catch (Exception e) {
            throw new ErrorConexionConIncentivosException();
        }
    }

    public void enviarDonaciones(DonacionesPorUUIDDTO dto) {
        String endpoint = this.direccionBase + "/donaciones";

        try {
            restClient.post()
                .uri(endpoint)
                .body(dto)
                .retrieve()
                .toBodilessEntity();
        } catch (Exception e) {
            throw new ErrorConexionConIncentivosException();
        }
    }

    public void marcarEntregada(UUID uuid) {
        String endpoint = this.direccionBase + "/donaciones/entregada/" + uuid;

        try {
            restClient.patch().uri(endpoint).retrieve().toBodilessEntity();
        } catch (Exception e) {
            throw new ErrorConexionConIncentivosException();
        }
    }
}
