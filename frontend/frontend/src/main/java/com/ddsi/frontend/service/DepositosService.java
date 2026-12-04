package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DepositosClient;
import com.ddsi.frontend.client.DonacionesApiDTOs.Direccion;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.model.Deposito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.client.RestClientException;

import java.util.List;

/**
 * Depósitos donde se reciben donaciones en persona ("Quiero donar").
 * Usa el endpoint configurado en DepositosClient o, si todavía no hay uno
 * (o no responde), los depósitos de ejemplo.
 */
@Service
public class DepositosService {

    private static final Logger log = LoggerFactory.getLogger(DepositosService.class);

    /** Depósitos de ejemplo para armar la pantalla hasta tener el endpoint real. */
    private static final List<Deposito> DEPOSITOS_DE_EJEMPLO = List.of(
            new Deposito("1", "Depósito Central Barracas", "Av. Montes de Oca 1120", -34.6455, -58.3822),
            new Deposito("2", "Depósito Norte Saavedra", "Av. García del Río 3200", -34.5560, -58.4870),
            new Deposito("3", "Depósito Oeste Ciudadela", "Av. Rivadavia 12500", -34.6370, -58.5390),
            new Deposito("4", "Depósito Sur Lanús", "Av. Hipólito Yrigoyen 4300", -34.7010, -58.3960),
            new Deposito("5", "Depósito Quilmes", "Av. Calchaquí 850", -34.7230, -58.2650),
            new Deposito("6", "Depósito San Martín", "Av. Ricardo Balbín 2100", -34.5750, -58.5380));

    private final DepositosClient client;
    private final DonacionesClient donaciones;

    public DepositosService(DepositosClient client, DonacionesClient donaciones) {
        this.client = client;
        this.donaciones = donaciones;
    }

    /**
     * Depósitos reales (GET /direcciones/depositos del servicio de donaciones), sin depósitos de ejemplo.
     * Si el servicio no responde, la lista queda vacía y se deja un aviso en "avisoDemostracion".
     */
    public void cargarRealesEn(Model model) {
        List<Deposito> depositos = List.of();
        try {
            depositos = donaciones.depositos().stream().map(DepositosService::aDeposito).toList();
        } catch (RestClientException e) {
            log.warn("No se pudieron consultar los depósitos: {}", e.getMessage());
            model.addAttribute("avisoDemostracion", "No pudimos conectarnos con el servicio de donaciones. Probá de nuevo en unos minutos.");
        }
        model.addAttribute("depositos", depositos);
        model.addAttribute("depositosMapa", depositos.stream().map(Deposito::paraMapa).toList());
        model.addAttribute("depositosDeEjemplo", false);
    }

    private static Deposito aDeposito(Direccion d) {
        String direccion = DonantePanelService.texto(d);
        boolean ubicado = d.latitud() != null && d.longitud() != null && (d.latitud() != 0 || d.longitud() != 0);
        return new Deposito(d.uuid() == null ? null : d.uuid().toString(), direccion == null ? "Depósito" : "Depósito " + direccion,
                direccion, ubicado ? d.latitud() : null, ubicado ? d.longitud() : null);
    }

    /** Carga en el modelo: depositos, depositosMapa y depositosDeEjemplo. */
    public void cargarEn(Model model) {
        List<Deposito> depositos = DEPOSITOS_DE_EJEMPLO;
        boolean deEjemplo = true;
        if (client.estaConfigurado()) {
            try {
                depositos = client.depositos();
                deEjemplo = false;
            } catch (RestClientException e) {
                log.warn("No se pudo consultar el endpoint de depósitos: {}", e.getMessage());
            }
        }
        model.addAttribute("depositos", depositos);
        model.addAttribute("depositosMapa", depositos.stream().map(Deposito::paraMapa).toList());
        model.addAttribute("depositosDeEjemplo", deEjemplo);
    }
}
