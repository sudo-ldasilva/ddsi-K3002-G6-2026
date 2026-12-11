package com.ddsi.frontend.service;

import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.client.LogisticaClient.DonacionEnEntrega;
import com.ddsi.frontend.client.LogisticaClient.Entrega;
import com.ddsi.frontend.client.LogisticaClient.Parada;
import com.ddsi.frontend.client.LogisticaClient.Ruta;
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

@Service
public class ChoferService {

    private static final Logger log = LoggerFactory.getLogger(ChoferService.class);

    private final LogisticaClient logistica;
    private final AlmacenFotos fotos;

    public ChoferService(LogisticaClient logistica, AlmacenFotos fotos) {
        this.logistica = logistica;
        this.fotos = fotos;
    }

    public RutaChofer rutaActual(String patente) {
        if (patente == null || patente.isBlank()) return null;
        String normalizada = normalizar(patente);
        for (Ruta r : logistica.rutasDeHoy()) {
            if (r.camion() == null || !normalizada.equals(normalizar(r.camion().patente))) continue;
            RutaChofer ruta = desdeLogistica(r);
            if (!ruta.isCompletada()) return ruta;
        }
        return null;
    }

    public List<RutaChofer> rutasRealizadas(String patente) {
        if (patente == null || patente.isBlank()) return List.of();
        String normalizada = normalizar(patente);
        List<RutaChofer> realizadas = new ArrayList<>();
        for (Ruta r : logistica.rutasDeHoy()) {
            if (r.camion() == null || !normalizada.equals(normalizar(r.camion().patente))) continue;
            RutaChofer ruta = desdeLogistica(r);
            if (ruta.isCompletada()) realizadas.add(ruta);
        }
        return realizadas;
    }

    public void iniciar(RutaChofer ruta) {
        logistica.iniciarRuta(UUID.fromString(ruta.id));
        ruta.iniciada = true;
    }

    public void registrarResultado(RutaChofer ruta, EntregaRuta entrega, boolean entregada, MultipartFile foto,
                                   String motivo) throws IOException {
        String urlFoto = fotos.guardar(foto);
        UUID uuid = UUID.fromString(entrega.id);
        logistica.cargarFoto(uuid, urlFoto);
        if (entregada) logistica.marcarEntregada(uuid);
        else logistica.marcarNoEntregada(uuid, motivo);
        entrega.estado = entregada ? "ENTREGADA" : "FALLIDA";
        entrega.foto = urlFoto;
        entrega.motivo = entregada ? null : motivo;
    }

    public boolean camionOcupado(String patente) {
        try {
            return rutaActual(patente) != null;
        } catch (RestClientException e) {
            return false;
        }
    }

    private RutaChofer desdeLogistica(Ruta r) {
        List<EntregaRuta> entregas = new ArrayList<>();
        boolean iniciada = false;
        if (r.paradas() != null) {
            for (Parada p : r.paradas()) {
                if (p.entregas() == null) continue;
                for (Entrega e : p.entregas()) {
                    if (e == null) continue;
                    String direccion = e.direccionEntidad() != null && e.direccionEntidad().direccion() != null
                            ? e.direccionEntidad().direccion()
                            : (e.donaciones() == null ? null : e.donaciones().stream()
                                .map(DonacionEnEntrega::direccionEntidad).filter(Objects::nonNull)
                                .map(LogisticaClient.DireccionLogistica::direccion).filter(Objects::nonNull)
                                .findFirst().orElse(null));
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
                    vista.foto = AlmacenFotos.paraMostrar(e.fotoConfirmacion());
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
        }
        return ruta;
    }

    private static String normalizar(String patente) {
        return patente == null ? "" : patente.replace(" ", "").toUpperCase();
    }
}
