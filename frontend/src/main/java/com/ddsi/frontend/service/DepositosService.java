package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DepositosClient;
import com.ddsi.frontend.client.DepositosClient.DireccionDeposito;
import com.ddsi.frontend.client.DonacionesApiDTOs.DireccionPedido;
import com.ddsi.frontend.model.Deposito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DepositosService {

    private static final Logger log = LoggerFactory.getLogger(DepositosService.class);

    private final DepositosClient client;
    private final UbicacionesService ubicaciones;

    public DepositosService(DepositosClient client, UbicacionesService ubicaciones) {
        this.client = client;
        this.ubicaciones = ubicaciones;
    }

    /** Depósitos donde se reciben donaciones, listos para mostrar. Lanza RestClientException si el servicio no responde. */
    public List<Deposito> listado() {
        return client.depositos().stream().map(this::aDeposito).toList();
    }

    /**
     * Dirección del depósito con ese id, para enviarla al registrar un ingreso (POST /donaciones).
     * Vacío si no existe; lanza RestClientException si el servicio de donaciones no responde.
     */
    public Optional<DireccionPedido> direccionDe(String id) {
        if (id == null || id.isBlank()) return Optional.empty();
        return client.depositos().stream()
                .filter(d -> id.equals(String.valueOf(d.uuid())))
                .findFirst()
                .map(d -> new DireccionPedido(d.callePrincipal(), d.calleEntre1(), d.calleEntre2(),
                        d.altura(), d.nroDepartamento(), d.ciudadId()));
    }

    public void cargarEn(Model model) {
        List<Deposito> depositos = List.of();
        try {
            depositos = listado();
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
