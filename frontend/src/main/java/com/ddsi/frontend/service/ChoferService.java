package com.ddsi.frontend.service;

import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.client.LogisticaClient.DonacionEnEntrega;
import com.ddsi.frontend.client.LogisticaClient.Entrega;
import com.ddsi.frontend.client.LogisticaClient.Parada;
import com.ddsi.frontend.client.LogisticaClient.Ruta;
import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.panel.DatosPanel;
import com.ddsi.frontend.panel.Modelos.DonacionDeposito;
import com.ddsi.frontend.panel.Modelos.EntregaRuta;
import com.ddsi.frontend.panel.Modelos.RutaChofer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Ruta del chofer: la toma del servicio de logística (GET /rutas/ruta_de_hoy, por la patente de su camión)
 * y, si no hay una o el servicio no responde, usa la ruta de ejemplo de {@link DatosPanel}.
 * TODO: el servicio de logística todavía no conoce a los choferes; el camión de cada uno es un dato fijo.
 */
@Service
public class ChoferService {

    private static final Logger log = LoggerFactory.getLogger(ChoferService.class);

    private final LogisticaClient logistica;
    private final DatosPanel datos;
    private final AlmacenFotos fotos;

    public ChoferService(LogisticaClient logistica, DatosPanel datos, AlmacenFotos fotos) {
        this.logistica = logistica;
        this.datos = datos;
        this.fotos = fotos;
    }

    /** Ruta actual del camión del chofer, o null si no tiene ninguna asignada. */
    public RutaChofer rutaActual() {
        try {
            String patente = normalizar(datos.chofer.patente());
            for (Ruta r : logistica.rutasDeHoy()) {
                if (r.camion() == null || !patente.equals(normalizar(r.camion().patente))) continue;
                RutaChofer ruta = desdeLogistica(r);
                if (!ruta.isCompletada()) return ruta;
            }
        } catch (RestClientException e) {
            log.warn("No se pudo consultar la ruta del chofer en logística: {}", e.getMessage());
        }
        return datos.rutaChofer;
    }

    /** "Inicié mi recorrido": avisa a logística (o, con la ruta de ejemplo, pasa las donaciones a "En traslado"). */
    public void iniciar(RutaChofer ruta) {
        if (ruta.real) {
            logistica.iniciarRuta(UUID.fromString(ruta.id));
        } else {
            ruta.entregas.forEach(e -> cambiarDonaciones(e, EstadoDonacionVista.EN_TRASLADO));
        }
        ruta.iniciada = true;
    }

    /**
     * Registra el resultado de la próxima entrega de la ruta (ENTREGADA o FALLIDA) con su foto.
     * Las donaciones de la entrega pasan a "Entregada" o vuelven al depósito. Si era la última, la ruta queda completada
     * y el camión vuelve a estar disponible.
     */
    public void registrarResultado(RutaChofer ruta, EntregaRuta entrega, boolean entregada, MultipartFile foto,
                                   String motivo) throws IOException {
        String urlFoto = fotos.guardar(foto);
        if (ruta.real) {
            UUID uuid = UUID.fromString(entrega.id);
            logistica.cargarFoto(uuid, urlFoto);
            if (entregada) logistica.marcarEntregada(uuid);
            else logistica.marcarNoEntregada(uuid, motivo);
        } else {
            cambiarDonaciones(entrega, entregada ? EstadoDonacionVista.ENTREGADA : EstadoDonacionVista.EN_DEPOSITO);
        }
        entrega.estado = entregada ? "ENTREGADA" : "FALLIDA";
        entrega.foto = urlFoto;
        entrega.motivo = entregada ? null : motivo;
        if (ruta.isCompletada()) {
            datos.rutasRealizadas.addFirst(ruta);
            if (ruta == datos.rutaChofer) datos.rutaChofer = null;
        }
    }

    /** Patente del camión del chofer si tiene una ruta en curso (el camión no está disponible). */
    public boolean camionOcupado(String patente) {
        RutaChofer ruta = datos.rutaChofer;
        return ruta != null && !ruta.isCompletada() && normalizar(ruta.patente).equals(normalizar(patente));
    }

    // ---------- Auxiliares ----------

    private RutaChofer desdeLogistica(Ruta r) {
        List<EntregaRuta> entregas = new ArrayList<>();
        boolean iniciada = false;
        if (r.paradas() != null) {
            for (Parada p : r.paradas()) {
                if (p.entregas() == null) continue;
                for (UUID id : p.entregas()) {
                    Entrega e = logistica.entrega(id);
                    if (e == null) continue;
                    String direccion = e.donaciones() == null ? null : e.donaciones().stream()
                            .map(DonacionEnEntrega::direccionEntidad).filter(Objects::nonNull)
                            .map(LogisticaClient.DireccionLogistica::direccion).filter(Objects::nonNull)
                            .findFirst().orElse(null);
                    List<String> donaciones = e.donaciones() == null ? List.of()
                            : e.donaciones().stream().map(d -> d.uuid().toString()).toList();
                    EntregaRuta vista = new EntregaRuta(e.uuid().toString(), e.razonSocial(),
                            direccion == null ? "Dirección no informada" : direccion, donaciones,
                            donaciones.stream().map(d -> "Donación " + d.substring(0, 8).toUpperCase()).toList());
                    vista.estado = switch (e.estado() == null ? "" : e.estado()) {
                        case "ENTREGADA" -> "ENTREGADA";
                        case "NO_RECIBIDA" -> "FALLIDA";
                        default -> "PENDIENTE";
                    };
                    vista.foto = e.fotoConfirmacion();
                    iniciada |= !"PENDIENTE".equals(e.estado());
                    entregas.add(vista);
                }
            }
        }
        RutaChofer ruta = new RutaChofer(r.uuid().toString(), r.fecha(), r.camion().patente, entregas);
        ruta.real = true;
        ruta.iniciada = iniciada;
        try {
            ruta.mapaUrl = logistica.mapaDeRuta(r.uuid());
        } catch (RestClientException ignorada) {
            // la ruta se muestra sin el enlace al mapa
        }
        return ruta;
    }

    private void cambiarDonaciones(EntregaRuta entrega, EstadoDonacionVista estado) {
        for (DonacionDeposito d : datos.deposito) {
            if (entrega.donaciones.contains(d.id)) d.estado = estado;
        }
    }

    private static String normalizar(String patente) {
        return patente == null ? "" : patente.replace(" ", "").toUpperCase();
    }
}
