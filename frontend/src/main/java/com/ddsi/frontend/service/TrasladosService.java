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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Cruza los recorridos del dia del servicio de logistica con sus entregas para saber, por cada
 * donacion independiente, en que camion viaja, a que direccion va, por donde pasa antes de llegar
 * y donde esta el camion ahora. Usa GraphQL de logistica.
 */
@Service
public class TrasladosService {

    private static final Logger log = LoggerFactory.getLogger(TrasladosService.class);
    private static final Set<String> ESTADOS_FINALES = Set.of("ENTREGADA", "NO_RECIBIDA");

    public record InfoTraslado(UUID entrega, String estadoEntrega, UUID ruta, java.time.LocalDate fecha, String camion,
                               String destino, String direccion, Double latitud, Double longitud, String recorridoUrl,
                               List<PuntoRecorrido> recorrido, PuntoRecorrido posicionCamion) {
    }

    private record ParadaConEntregas(PuntoRecorrido punto, List<Entrega> entregas) {
    }

    private final LogisticaClient logistica;

    public TrasladosService(LogisticaClient logistica) {
        this.logistica = logistica;
    }

    public Map<UUID, InfoTraslado> porDonacion() {
        Map<UUID, InfoTraslado> resultado = new HashMap<>();
        try {
            for (Ruta ruta : logistica.rutasDeHoy()) {
                agregarRuta(ruta, resultado);
            }
        } catch (RestClientException e) {
            log.warn("No se pudieron consultar los recorridos de logistica: {}", e.getMessage());
        }
        return resultado;
    }

    private void agregarRuta(Ruta ruta, Map<UUID, InfoTraslado> resultado) {
        if (ruta.paradas() == null) return;
        String camion = ruta.camion() == null ? null : ruta.camion().patente;
        String recorridoUrl = urlRecorrido(ruta.uuid());

        List<ParadaConEntregas> paradas = new ArrayList<>();
        DireccionLogistica direccionDeposito = null;
        for (Parada parada : ruta.paradas()) {
            List<Entrega> entregas = parada.entregas() == null ? List.of() : parada.entregas().stream().filter(Objects::nonNull).toList();
            if (entregas.isEmpty()) continue; // deposito al inicio y al final
            DonacionEnEntrega referencia = entregas.stream()
                    .filter(e -> e.donaciones() != null).flatMap(e -> e.donaciones().stream())
                    .filter(Objects::nonNull).findFirst().orElse(null);
            if (direccionDeposito == null && referencia != null) direccionDeposito = referencia.direccionDeposito();
            DireccionLogistica destino = parada.direccion() != null ? parada.direccion() : (referencia == null ? null : referencia.direccionEntidad());
            String nombre = referencia != null && referencia.razonSocial() != null ? referencia.razonSocial()
                    : entregas.getFirst().razonSocial();
            boolean visitada = entregas.stream().allMatch(e -> ESTADOS_FINALES.contains(e.estado()));
            paradas.add(new ParadaConEntregas(punto(paradas.size() + 1, nombre, destino, visitada), entregas));
        }
        if (paradas.isEmpty()) return;

        PuntoRecorrido deposito = punto(0, "Depósito", direccionDeposito, true);
        PuntoRecorrido posicionCamion = deposito;
        for (ParadaConEntregas p : paradas) {
            if (p.punto().visitada()) posicionCamion = p.punto();
        }

        for (int i = 0; i < paradas.size(); i++) {
            List<PuntoRecorrido> recorrido = new ArrayList<>();
            recorrido.add(deposito);
            for (int j = 0; j <= i; j++) recorrido.add(paradas.get(j).punto());
            List<PuntoRecorrido> recorridoInmutable = List.copyOf(recorrido);

            PuntoRecorrido destino = paradas.get(i).punto();
            for (Entrega entrega : paradas.get(i).entregas()) {
                if (entrega.donaciones() == null) continue;
                for (DonacionEnEntrega d : entrega.donaciones()) {
                    if (d == null || d.uuid() == null) continue;
                    resultado.put(d.uuid(), new InfoTraslado(entrega.uuid(), entrega.estado(), ruta.uuid(), ruta.fecha(), camion,
                            d.razonSocial() != null ? d.razonSocial() : entrega.razonSocial(),
                            destino.direccion(), destino.latitud(), destino.longitud(),
                            recorridoUrl, recorridoInmutable, posicionCamion));
                }
            }
        }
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
