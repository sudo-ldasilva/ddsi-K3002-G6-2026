package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.EstadoDonacion;
import com.ddsi.donaciones.dto.DonacionIndependienteLogisticaDTO;
import com.ddsi.donaciones.repository.DonacionIndependienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class EnvioALogisticaScheduler {

    DonacionIndependienteRepository donacionIndependienteRepository;

    private final RestClient restClient;
    private static final String URL_DONACIONES = "http://localhost:8083/rutas";

    @Autowired
    public EnvioALogisticaScheduler(DonacionIndependienteRepository donacionIndependienteRepository) {
        this.donacionIndependienteRepository = donacionIndependienteRepository;
        this.restClient = RestClient.builder().build();
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void enviarDonacionesAsignadas(){
        // TODO SQL Magic right here please
        ArrayList<DonacionIndependiente> donacionesAsignadas = donacionIndependienteRepository.findAll().stream().filter(d -> d.getEstadoActual().getEstado().equals(EstadoDeDonacion.ASIGNACION_REALIZADA)).collect(Collectors.toCollection(ArrayList::new));

        ArrayList<DonacionIndependienteLogisticaDTO> request = donacionesAsignadas.stream().map(d -> new DonacionIndependienteLogisticaDTO(
                d.getUUID(), d.pesoTotal(), d.volumenTotal(), d.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(),
                d.getNecesidad().getCampania().getEntidadBeneficiaria().getRazonSocial(), d.getNecesidad().getCampania().getEntidadBeneficiaria().getDireccion(),
                d.getDonacion().getDireccionDeposito()
        )).collect(Collectors.toCollection(ArrayList::new));

        restClient
                .post()
                .uri(URL_DONACIONES)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();

        donacionesAsignadas.forEach(d -> d.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.LISTA_PARA_ENTREGAR, LocalDateTime.now())));
    }
}
