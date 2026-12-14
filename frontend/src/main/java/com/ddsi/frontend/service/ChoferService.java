package com.ddsi.frontend.service;

import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.client.LogisticaClient.DireccionLogistica;
import com.ddsi.frontend.client.LogisticaClient.DonacionEnEntrega;
import com.ddsi.frontend.client.LogisticaClient.Entrega;
import com.ddsi.frontend.client.LogisticaClient.Parada;
import com.ddsi.frontend.client.LogisticaClient.Ruta;
import com.ddsi.frontend.panel.Modelos.ParadaRuta;
import com.ddsi.frontend.panel.Modelos.RutaChofer;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class ChoferService {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final LogisticaClient logistica;

    public ChoferService(LogisticaClient logistica) {
        this.logistica = logistica;
    }

    /** Ruta de hoy del camión que todavía no se cerró (null si no tiene ninguna). */
    public RutaChofer rutaActual(String patente) {
        for (Ruta r : rutasDeHoyDelCamion(patente)) {
            RutaChofer ruta = desdeLogistica(r);
            if (!ruta.isCompletada()) return ruta;
        }
        return null;
    }

    /** Rutas de hoy que el chofer ya cerró (volvió al depósito e informó la disponibilidad del camión). */
    public List<RutaChofer> rutasRealizadas(String patente) {
        List<RutaChofer> realizadas = new ArrayList<>();
        for (Ruta r : rutasDeHoyDelCamion(patente)) {
            RutaChofer ruta = desdeLogistica(r);
            if (ruta.isCompletada()) realizadas.add(ruta);
        }
        return realizadas;
    }

    public void iniciar(RutaChofer ruta) {
        logistica.iniciarRuta(UUID.fromString(ruta.id));
        ruta.iniciada = true;
    }

    /** El chofer llegó a la parada (siempre la siguiente de la ruta; logística lo valida). */
    public void registrarLlegada(RutaChofer ruta, ParadaRuta parada) {
        logistica.registrarParadaVisitada(UUID.fromString(ruta.id), UUID.fromString(parada.id));
        parada.visitada = true;
    }

    /** El chofer no pasó por la parada: logística marca sus entregas como fallidas. */
    public void registrarNoVisita(RutaChofer ruta, ParadaRuta parada) {
        logistica.registrarParadaNoVisitada(UUID.fromString(ruta.id), UUID.fromString(parada.id));
        parada.visitada = true;
        parada.omitida = true;
    }

    /** De vuelta en el depósito: si el camión queda disponible para cargarlo con nuevas entregas. */
    public void informarDisponibilidad(RutaChofer ruta, boolean disponible) {
        logistica.informarDisponibilidadCamion(UUID.fromString(ruta.id), disponible);
        ruta.camionDisponible = disponible;
    }

    /** Disponibilidad del camión según logística (null si no se encontró). */
    public Boolean camionDisponible(String patente) {
        if (patente == null || patente.isBlank()) return null;
        String normalizada = normalizar(patente);
        return logistica.camiones().stream()
                .filter(c -> normalizada.equals(normalizar(c.patente)))
                .map(c -> c.disponible)
                .findFirst().orElse(null);
    }

    public boolean camionOcupado(String patente) {
        try {
            return rutaActual(patente) != null;
        } catch (RestClientException e) {
            return false;
        }
    }

    private List<Ruta> rutasDeHoyDelCamion(String patente) {
        if (patente == null || patente.isBlank()) return List.of();
        String normalizada = normalizar(patente);
        return logistica.rutasDeHoy().stream()
                .filter(r -> r.camion() != null && normalizada.equals(normalizar(r.camion().patente)))
                .toList();
    }

    private RutaChofer desdeLogistica(Ruta r) {
        List<Parada> paradasLogistica = r.paradas() == null ? List.of() : r.paradas();
        List<ParadaRuta> paradas = new ArrayList<>();
        DireccionLogistica direccionDeposito = null;
        // Primero las paradas en entidades (de sus entregas sale también la dirección del depósito)
        List<ParadaRuta> provisorias = new ArrayList<>();
        for (int i = 0; i < paradasLogistica.size(); i++) {
            Parada p = paradasLogistica.get(i);
            if (p.esDeposito()) {
                provisorias.add(null);
                continue;
            }
            List<Entrega> entregas = p.entregas() == null ? List.of() : p.entregas().stream().filter(Objects::nonNull).toList();
            DonacionEnEntrega referencia = entregas.stream()
                    .filter(e -> e.donaciones() != null).flatMap(e -> e.donaciones().stream())
                    .filter(Objects::nonNull).findFirst().orElse(null);
            if (direccionDeposito == null && referencia != null) direccionDeposito = referencia.direccionDeposito();
            String nombre = referencia != null && referencia.razonSocial() != null ? referencia.razonSocial()
                    : entregas.isEmpty() ? "Entidad beneficiaria" : entregas.getFirst().razonSocial();
            List<String> bienes = entregas.stream()
                    .filter(e -> e.donaciones() != null).flatMap(e -> e.donaciones().stream())
                    .filter(d -> d != null && d.uuid() != null)
                    .map(d -> "Donación " + d.uuid().toString().substring(0, 8).toUpperCase())
                    .toList();
            provisorias.add(new ParadaRuta(p.uuid().toString(), i, nombre,
                    texto(referencia == null ? null : referencia.direccionEntidad()), false, bienes));
        }
        String textoDeposito = texto(direccionDeposito);
        for (int i = 0; i < paradasLogistica.size(); i++) {
            Parada p = paradasLogistica.get(i);
            ParadaRuta vista = provisorias.get(i);
            if (vista == null) {
                vista = new ParadaRuta(p.uuid().toString(), i, "Depósito (regreso)",
                        textoDeposito, true, List.of());
//        List<EntregaRuta> entregas = new ArrayList<>();
//        boolean iniciada = false;
//        if (r.paradas() != null) {
//            for (Parada p : r.paradas()) {
//                if (p.entregas() == null) continue;
//                for (Entrega e : p.entregas()) {
//                    if (e == null) continue;
//                    String direccion = e.direccionEntidad() != null && e.direccionEntidad().direccion() != null
//                            ? e.direccionEntidad().direccion()
//                            : (e.donaciones() == null ? null : e.donaciones().stream()
//                                .map(DonacionEnEntrega::direccionEntidad).filter(Objects::nonNull)
//                                .map(LogisticaClient.DireccionLogistica::direccion).filter(Objects::nonNull)
//                                .findFirst().orElse(null));
//                    List<String> donaciones = e.donaciones() == null ? List.of()
//                            : e.donaciones().stream().map(d -> d.uuid().toString()).toList();
//                    EntregaRuta vista = new EntregaRuta(e.uuid().toString(), e.razonSocial(),
//                            direccion == null ? "Dirección no informada" : direccion, donaciones,
//                            donaciones.stream().map(d -> "Donación " + d.substring(0, 8).toUpperCase()).toList());
//                    vista.estado = switch (e.estado() == null ? "" : e.estado()) {
//                        case "ENTREGADA" -> "ENTREGADA";
//                        case "NO_RECIBIDA" -> "FALLIDA";
//                        default -> "PENDIENTE";
//                    };
//                    vista.foto = AlmacenFotos.paraMostrar(e.fotoConfirmacion());
//                    iniciada |= !"PENDIENTE".equals(e.estado());
//                    entregas.add(vista);
//                }

            }
            vista.visitada = p.visitada();
            vista.omitida = p.noVisitada();
            vista.horaVisita = p.fechaVisita() == null ? null : p.fechaVisita().format(HORA);
            paradas.add(vista);
        }

        RutaChofer ruta = new RutaChofer(r.uuid().toString(), r.fecha(), r.camion().patente, paradas);
        ruta.real = true;
        ruta.direccionDeposito = textoDeposito;
        ruta.iniciada = r.iniciada();
        ruta.camionDisponible = r.camionDisponibleAlFinalizar();
        // Solo se muestra cómo llegar a la próxima parada, y una vez iniciado el recorrido
        if (ruta.iniciada && !ruta.isFinalizada()) {
            try {
                String url = logistica.mapaSiguienteTramo(r.uuid());
                url = url == null ? null : url.replace("\"", "").trim();
                ruta.mapaTramoUrl = url != null && url.startsWith("http") ? url : null;
            } catch (RestClientException ignorada) {
                // sin link al tramo
            }
        }
        return ruta;
    }

    private static String texto(DireccionLogistica d) {
        if (d == null || d.direccion() == null) return "Dirección no informada";
        return d.direccion() + (d.ciudad() == null ? "" : ", " + d.ciudad());
    }

    private static String normalizar(String patente) {
        return patente == null ? "" : patente.replace(" ", "").toUpperCase();
    }
}