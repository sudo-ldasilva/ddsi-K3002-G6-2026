package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DepositosClient;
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
            new Deposito("1", "Depósito Central Barracas", "Av. Montes de Oca 1120, Barracas, CABA", "CABA Sur",
                    List.of("Alimentos", "Higiene", "Indumentaria", "Bazar"), -34.6455, -58.3822),
            new Deposito("2", "Depósito Norte Saavedra", "Av. García del Río 3200, Saavedra, CABA", "CABA Norte",
                    List.of("Alimentos", "Útiles escolares", "Indumentaria"), -34.5560, -58.4870),
            new Deposito("3", "Depósito Oeste Ciudadela", "Av. Rivadavia 12500, Ciudadela, Buenos Aires", "GBA Oeste",
                    List.of("Mobiliario", "Electrodomésticos", "Bazar"), -34.6370, -58.5390),
            new Deposito("4", "Depósito Sur Lanús", "Av. Hipólito Yrigoyen 4300, Lanús Oeste, Buenos Aires", "GBA Sur",
                    List.of("Alimentos", "Higiene", "Útiles escolares"), -34.7010, -58.3960),
            new Deposito("5", "Depósito Quilmes", "Av. Calchaquí 850, Quilmes, Buenos Aires", "GBA Sur",
                    List.of("Indumentaria", "Mobiliario"), -34.7230, -58.2650),
            new Deposito("6", "Depósito San Martín", "Av. Ricardo Balbín 2100, San Martín, Buenos Aires", "GBA Norte",
                    List.of("Alimentos", "Electrodomésticos", "Higiene"), -34.5750, -58.5380));

    private final DepositosClient client;

    public DepositosService(DepositosClient client) {
        this.client = client;
    }

    /** Carga en el modelo: depositos, depositosMapa, depositosDeEjemplo y tiposDeBien. */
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
        model.addAttribute("tiposDeBien", depositos.stream()
                .flatMap(d -> d.tiposDeBien == null ? java.util.stream.Stream.empty() : d.tiposDeBien.stream())
                .distinct().sorted().toList());
    }
}
