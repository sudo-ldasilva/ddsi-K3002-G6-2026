package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DepositosClient;
import com.ddsi.frontend.model.Deposito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Service
public class DepositosService {

    private static final Logger log = LoggerFactory.getLogger(DepositosService.class);

    private final DepositosClient client;

    public DepositosService(DepositosClient client) {
        this.client = client;
    }

    public void cargarEn(Model model) {
        List<Deposito> depositos = List.of();
        if (client.estaConfigurado()) {
            try {
                depositos = client.depositos();
            } catch (RestClientException e) {
                log.warn("No se pudo consultar el endpoint de depósitos: {}", e.getMessage());
                model.addAttribute("avisoDemostracion", "No pudimos cargar los depósitos en este momento.");
            }
        } else {
            log.warn("No hay endpoint de depósitos configurado");
            model.addAttribute("avisoDemostracion", "No pudimos cargar los depósitos en este momento.");
        }
        model.addAttribute("depositos", depositos);
        model.addAttribute("depositosMapa", depositos.stream().map(Deposito::paraMapa).toList());
        model.addAttribute("depositosDeEjemplo", false);
    }
}
