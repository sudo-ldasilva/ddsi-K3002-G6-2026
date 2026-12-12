package com.ddsi.frontend.service;

import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.client.LogisticaClient.DireccionLogistica;
import com.ddsi.frontend.client.LogisticaClient.DonacionEnEntrega;
import com.ddsi.frontend.client.LogisticaClient.Entrega;
import com.ddsi.frontend.client.LogisticaClient.Parada;
import com.ddsi.frontend.client.LogisticaClient.Ruta;
import com.ddsi.frontend.panel.Modelos.PuntoRecorrido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Cruza los recorridos del día del servicio de logística con sus entregas para saber, por cada
 * donación independiente, en qué camión viaja, a qué dirección va, por dónde pasa antes de llegar
 * y dónde está el camión ahora (la última parada que el chofer registró como visitada).
 * GET /rutas/ruta_de_hoy, GET /entregas/{uuid} y GET /rutas/{uuid}/mapa.
 */
@Service
public class TrasladosService {

    private static final Logger log = LoggerFactory.getLogger(TrasladosService.class);

    /**
     * Estados de entrega que indican que el camión ya pasó por la parada (si la entidad ya confirmó, el camión
     * llegó aunque el chofer no lo haya registrado).
     */
    private static final Set<String> ESTADOS_FINALES = Set.of("ENTREGADA", "NO_RECIBIDA");

    /**
     * Datos de logística de una donación en recorrido. {@code recorrido} va del depósito hasta la parada
     * de esta donación (sin las paradas posteriores) y {@code posicionCamion} es la última parada visitada.
     */
    public record InfoTraslado(UUID entrega, String estadoEntrega, UUID ruta, String camion, String destino,
                               String direccion, Double latitud, Double longitud, String recorridoUrl,
                               List<PuntoRecorrido> recorrido, PuntoRecorrido posicionCamion,
                               boolean paradaVisitada, LocalDateTime fechaLimiteConfirmacion) {
    }

    /** Parada de la ruta con entregas (las del depósito al salir y al volver no tienen). */
    private record ParadaConEntregas(PuntoRecorrido punto, List<Entrega> entregas) {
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
                agregarRuta(ruta, resultado);
            }
        } catch (RestClientException e) {
            log.warn("No se pudieron consultar los recorridos de logística: {}", e.getMessage());
        }
        return resultado;
    }

    private void agregarRuta(Ruta ruta, Map<UUID, InfoTraslado> resultado) {
        if (ruta.paradas() == null) return;
        String camion = ruta.camion() == null ? null : ruta.camion().patente;
        String recorridoUrl = urlRecorrido(ruta.uuid());

        // Paradas en el orden de la ruta (logística ya las guarda en el orden óptimo)
        List<ParadaConEntregas> paradas = new ArrayList<>();
        DireccionLogistica direccionDeposito = null;
        boolean volvioAlDeposito = false;
        for (int i = 0; i < ruta.paradas().size(); i++) {
            Parada parada = ruta.paradas().get(i);
            List<Entrega> entregas = entregasDe(parada);
            if (entregas.isEmpty()) { // depósito (el regreso, al final de la ruta; las rutas viejas también lo traen al inicio)
                if (i > 0 && i == ruta.paradas().size() - 1) volvioAlDeposito = parada.visitada();
                continue;
            }
            DonacionEnEntrega referencia = entregas.stream()
                    .filter(e -> e.donaciones() != null).flatMap(e -> e.donaciones().stream())
                    .filter(Objects::nonNull).findFirst().orElse(null);
            if (direccionDeposito == null && referencia != null) direccionDeposito = referencia.direccionDeposito();
            DireccionLogistica destino = referencia == null ? null : referencia.direccionEntidad();
            String nombre = referencia != null && referencia.razonSocial() != null ? referencia.razonSocial()
                    : entregas.getFirst().razonSocial();
            // La informa el chofer al llegar a la parada
            boolean visitada = parada.visitada();
            paradas.add(new ParadaConEntregas(punto(paradas.size() + 1, nombre, destino, visitada), entregas));
        }
        if (paradas.isEmpty()) return;

        PuntoRecorrido deposito = punto(0, "Depósito", direccionDeposito, true);
        // Ubicación real del camión: la última parada (en el orden de la ruta) que el chofer registró como visitada
        PuntoRecorrido posicionCamion = deposito;
        for (ParadaConEntregas p : paradas) {
            if (p.punto().visitada()) posicionCamion = p.punto();
        }
        if (volvioAlDeposito) {
            // Ya terminó el recorrido: el camión está de vuelta en el depósito
            posicionCamion = punto(paradas.size() + 1, "Depósito (de regreso)", direccionDeposito, true);
        }

        for (int i = 0; i < paradas.size(); i++) {
            // Recorrido de las donaciones de esta parada: depósito + paradas 1..i+1
            List<PuntoRecorrido> recorrido = new ArrayList<>();
            recorrido.add(deposito);
            for (int j = 0; j <= i; j++) recorrido.add(paradas.get(j).punto());
            List<PuntoRecorrido> recorridoInmutable = List.copyOf(recorrido);

            PuntoRecorrido destino = paradas.get(i).punto();
            for (Entrega entrega : paradas.get(i).entregas()) {
                if (entrega.donaciones() == null) continue;
                for (DonacionEnEntrega d : entrega.donaciones()) {
                    if (d == null || d.uuid() == null) continue;
                    resultado.put(d.uuid(), new InfoTraslado(entrega.uuid(), entrega.estado(), ruta.uuid(), camion,
                            d.razonSocial() != null ? d.razonSocial() : entrega.razonSocial(),
                            destino.direccion(), destino.latitud(), destino.longitud(),
                            recorridoUrl, recorridoInmutable, posicionCamion,
                            destino.visitada(), entrega.fechaLimiteConfirmacion()));
                }
            }
        }
    }

    private List<Entrega> entregasDe(Parada parada) {
        if (parada.entregas() == null) return List.of();
        List<Entrega> entregas = new ArrayList<>();
        for (UUID id : parada.entregas()) {
            Entrega entrega = logistica.entrega(id);
            if (entrega != null) entregas.add(entrega);
        }
        return entregas;
    }

    private static PuntoRecorrido punto(int orden, String nombre, DireccionLogistica d, boolean visitada) {
        String direccion = d == null || d.direccion() == null ? null
                : d.direccion() + (d.ciudad() == null ? "" : ", " + d.ciudad());
        return new PuntoRecorrido(orden, nombre, direccion, d == null ? null : d.latitud(),
                d == null ? null : d.longitud(), visitada);
    }

    private String urlRecorrido(UUID ruta) {
        if (ruta == null) return null;
        try {
            String url = logistica.mapaDeRuta(ruta);
            return url != null && url.startsWith("http") ? url.replace("\"", "") : null;
        } catch (RestClientException e) {
            return null;
        }
    }
}