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

/**
 * Depósitos donde se reciben donaciones en persona ("Dónde donar", "Quiero donar" y /depositos).
 * Vienen de GET /direcciones/depositos del servicio de donaciones; si no responde,
 * se muestran depósitos de ejemplo con un aviso.
 */
@Service
public class DepositosService {

    private static final Logger log = LoggerFactory.getLogger(DepositosService.class);

    /** Depósitos de ejemplo para cuando el servicio de donaciones no responde. */
    private static final List<Deposito> DEPOSITOS_DE_EJEMPLO = List.of(
            new Deposito("1", "Depósito Central Barracas", "Av. Montes de Oca 1120", -34.6455, -58.3822),
            new Deposito("2", "Depósito Norte Saavedra", "Av. García del Río 3200", -34.5560, -58.4870),
            new Deposito("3", "Depósito Oeste Ciudadela", "Av. Rivadavia 12500", -34.6370, -58.5390),
            new Deposito("4", "Depósito Sur Lanús", "Av. Hipólito Yrigoyen 4300", -34.7010, -58.3960),
            new Deposito("5", "Depósito Quilmes", "Av. Calchaquí 850", -34.7230, -58.2650),
            new Deposito("6", "Depósito San Martín", "Av. Ricardo Balbín 2100", -34.5750, -58.5380));

    private final DepositosClient client;
    private final UbicacionesService ubicaciones;

    public DepositosService(DepositosClient client, UbicacionesService ubicaciones) {
        this.client = client;
        this.ubicaciones = ubicaciones;
    }

    /** Carga en el modelo: depositos, depositosMapa, depositosDeEjemplo y depositosConMapa. */
    public void cargarEn(Model model) {
        List<Deposito> depositos = DEPOSITOS_DE_EJEMPLO;
        boolean deEjemplo = true;
        try {
            depositos = client.depositos().stream().map(this::aDeposito).toList();
            deEjemplo = false;
        } catch (RestClientException e) {
            log.warn("No se pudo consultar GET /direcciones/depositos del servicio de donaciones: {}", e.getMessage());
        }
        model.addAttribute("depositos", depositos);
        model.addAttribute("depositosMapa", depositos.stream().map(Deposito::paraMapa).toList());
        model.addAttribute("depositosDeEjemplo", deEjemplo);
        // El servicio de donaciones todavía no envía coordenadas: sin ninguna, el mapa no se muestra
        model.addAttribute("depositosConMapa",
                depositos.stream().anyMatch(d -> d.latitud != null && d.longitud != null));
    }

    /** "Av. Medrano 951" como nombre; departamento, entrecalles y ciudad como detalle. */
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
