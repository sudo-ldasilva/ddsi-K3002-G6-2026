package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DepositosClient;
import com.ddsi.frontend.client.DepositosClient.DireccionDeposito;
import com.ddsi.frontend.model.Deposito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;

@Service
public class DepositosService {

    private static final Logger log = LoggerFactory.getLogger(DepositosService.class);

    private final DepositosClient client;
    private final UbicacionesService ubicaciones;

    public DepositosService(DepositosClient client, UbicacionesService ubicaciones) {
        this.client = client;
        this.ubicaciones = ubicaciones;
    }

    public void cargarEn(Model model) {
        List<Deposito> depositos = List.of();
        try {
            depositos = client.depositos().stream().map(this::aDeposito).toList();
        } catch (RestClientException e) {
            log.warn("No se pudo consultar GET /direcciones/depositos del servicio de donaciones: {}", e.getMessage());
            model.addAttribute("avisoDemostracion", "No pudimos cargar los depósitos en este momento.");
        }
        model.addAttribute("depositos", depositos);
        model.addAttribute("depositosMapa", depositos.stream().map(Deposito::paraMapa).toList());
        model.addAttribute("depositosDeEjemplo", false);
        model.addAttribute("depositosConMapa",
                depositos.stream().anyMatch(d -> d.latitud != null && d.longitud != null));
    }

    private Deposito aDeposito(DireccionDeposito d) {
        String nombre = unir(" ", d.callePrincipal(), d.altura());
        List<String> detalle = new ArrayList<>();
        if (tieneTexto(d.nroDepartamento())) detalle.add("Depto. " + d.nroDepartamento().trim());
        if (tieneTexto(d.calleEntre1()) && tieneTexto(d.calleEntre2())) {
            detalle.add("entre " + d.calleEntre1().trim() + " y " + d.calleEntre2().trim());
        } else if (tieneTexto(d.calleEntre1()) || tieneTexto(d.calleEntre2())) {
            detalle.add("cerca de " + unir("", d.calleEntre1(), d.calleEntre2()));
        }
        String ciudad = ubicaciones.nombreCiudad(d.ciudadId());
        if (tieneTexto(ciudad)) detalle.add(ciudad);
        return new Deposito(d.uuid() == null ? null : d.uuid().toString(),
                nombre.isEmpty() ? "Depósito" : nombre, String.join(" · ", detalle), d.latitud(), d.longitud());
    }

    private static String unir(String separador, String... partes) {
        List<String> conTexto = new ArrayList<>();
        for (String parte : partes) if (tieneTexto(parte)) conTexto.add(parte.trim());
        return String.join(separador, conTexto);
    }

    private static boolean tieneTexto(String texto) {
        return texto != null && !texto.isBlank();
    }
}
