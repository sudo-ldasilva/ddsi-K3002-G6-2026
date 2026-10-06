package com.ddsi.incentivos.services;

import com.ddsi.incentivos.dto.DonacionesPorMailDTO;
import com.ddsi.incentivos.domain.Donante.Contacto;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;

import java.util.ArrayList;

@Service
public class DonacionesService {

    private final RestClient restClient;

    @Value("${servicios.donaciones.direccion}")
    private String direccionBase;

    // @Autowired
    // private GestorIncentivos gestorIncentivos;

    public DonacionesService() {
        this.restClient = RestClient.builder().build();
    }

    public ArrayList<DonacionesPorMailDTO> getDonacionesPorMail() {
        String endpoint = this.direccionBase + "donaciones/independientesPorMail";
        return restClient
                .get()
                .uri(endpoint)
                .retrieve()
                .body(new ParameterizedTypeReference<ArrayList<DonacionesPorMailDTO>>() {});
    }

    public ArrayList<Contacto> getMediosDeContacto(String mailDonante) {
        String endpoint = this.direccionBase + "donantes/" + mailDonante + "/contactos";
        return restClient
                .get()
                .uri(endpoint)
                .retrieve()
                .body(new ParameterizedTypeReference<ArrayList<Contacto>>() {});
    }
}
