package com.ddsi.frontend.service;

import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.client.LogisticaClient.DonacionEnEntrega;
import com.ddsi.frontend.client.LogisticaClient.Entrega;
import com.ddsi.frontend.client.LogisticaClient.Parada;
import com.ddsi.frontend.client.LogisticaClient.Ruta;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Cruza los recorridos del día del servicio de logística con sus entregas para saber, por cada
 * donación independiente, en qué camión viaja, a qué dirección va y cuál es su entrega.
 * GET /rutas/ruta_de_hoy, GET /entregas/{uuid} y GET /rutas/{uuid}/mapa.
 */
@Service
public class TrasladosService {

    private static final Logger log = LoggerFactory.getLogger(TrasladosService.class);

    /** Datos de logística de una donación en recorrido. */
    public record InfoTraslado(UUID entrega, String estadoEntrega, UUID ruta, String camion, String destino,
                               String direccion, Double latitud, Double longitud, String recorridoUrl) {
    }

    private final LogisticaClient logistica;

    public TrasladosService(LogisticaClient logistica) {
        this.logistica = logistica;
    }

    /** Mapa donación independiente -> traslado. Si logística no responde, devuelve un mapa vacío. */
    public Map<UUID, InfoTraslado> porDonacion() {
        Map<UUID, InfoTraslado> resultado = new HashMap<>();
        try {
            for (Ruta ruta : logistica.rutasDeHoy()) {
                String camion = ruta.camion() == null ? null : ruta.camion().patente;
                String recorrido = urlRecorrido(ruta.uuid());
                if (ruta.paradas() == null) continue;
                for (Parada parada : ruta.paradas()) {
                    if (parada.entregas() == null) continue;
                    for (UUID idEntrega : parada.entregas()) {
                        Entrega entrega = logistica.entrega(idEntrega);
                        if (entrega == null || entrega.donaciones() == null) continue;
                        for (DonacionEnEntrega d : entrega.donaciones()) {
                            var destino = d.direccionEntidad();
                            resultado.put(d.uuid(), new InfoTraslado(entrega.uuid(), entrega.estado(), ruta.uuid(), camion,
                                    d.razonSocial() != null ? d.razonSocial() : entrega.razonSocial(),
                                    destino == null ? null : destino.direccion() + (destino.ciudad() == null ? "" : ", " + destino.ciudad()),
                                    destino == null ? null : destino.latitud(),
                                    destino == null ? null : destino.longitud(),
                                    recorrido));
                        }
                    }
                }
            }
        } catch (RestClientException e) {
            log.warn("No se pudieron consultar los recorridos de logística: {}", e.getMessage());
        }
        return resultado;
    }

    private String urlRecorrido(UUID ruta) {
        try {
            String url = logistica.mapaDeRuta(ruta);
            return url != null && url.startsWith("http") ? url.replace("\"", "") : null;
        } catch (RestClientException e) {
            return null;
        }
    }
}
