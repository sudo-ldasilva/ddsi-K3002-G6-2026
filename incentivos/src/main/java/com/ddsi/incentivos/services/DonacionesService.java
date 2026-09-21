package com.ddsi.incentivos.services;

import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.dto.DonacionesPorMailDTO;
import com.ddsi.incentivos.domain.Donante.Contacto;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class DonacionesService {

    private final RestClient restClient;
    private static final String URL_BASE = "http://localhost:8080/";

    @Autowired
    private GestorIncentivos gestorIncentivos;

    public DonacionesService() {
        this.restClient = RestClient.builder().build();
    }

    public ArrayList<DonacionesPorMailDTO> getDonacionesPorMail() {
        String endpoint = URL_BASE + "donaciones/independientesPorMail";
        return restClient
                .get()
                .uri(endpoint)
                .retrieve()
                .body(new ParameterizedTypeReference<ArrayList<DonacionesPorMailDTO>>() {});
    }

    public ArrayList<Contacto> getMediosDeContacto(String mailDonante) {
        String endpoint = URL_BASE + "donantes/" + mailDonante + "/contactos";
        return restClient
                .get()
                .uri(endpoint)
                .retrieve()
                .body(new ParameterizedTypeReference<ArrayList<Contacto>>() {});
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void registrarDonantes() {
        String endpoint = URL_BASE + "donantes";
        ArrayList<Donante> posiblesNuevosDonantes = restClient.get().uri(endpoint).retrieve().body(new ParameterizedTypeReference<ArrayList<Donante>>() {});
        ArrayList<Donante> donantesActuales = gestorIncentivos.getDonantes();
        ArrayList<Donante> donantesARegistrar = posiblesNuevosDonantes.stream().filter(nd -> !donantesActuales.contains(nd)).collect(Collectors.toCollection(ArrayList::new));
        donantesARegistrar.forEach(donante -> {gestorIncentivos.agregarDonante(donante);});
    }
}
