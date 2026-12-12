package com.ddsi.frontend.client;

import com.ddsi.frontend.security.SesionFrontend;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Cliente HTTP del servicio de logística (por defecto http://localhost:8083): camiones, rutas y entregas.
 * URL base: servicios.logistica.direccion (variable de entorno SERVICIOS_LOGISTICA_DIRECCION).
 */
@Component
public class LogisticaClient {

    /** Camión tal como lo devuelve GET /camiones (CamionDTO). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CamionApi {
        public String patente;
        public double capacidadVolumen;
        public double capacidadCarga;
        public double altura;
        public boolean disponible;
        /** CamionDTO ya no lo informa: si no viene, el camión está activo. */
        public Boolean activo;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DireccionLogistica(UUID uuid, String direccion, String ciudad, String pais, Double latitud, Double longitud) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DonacionEnEntrega(UUID uuid, String razonSocial, UUID uuidEntidad,
                                    DireccionLogistica direccionEntidad, DireccionLogistica direccionDeposito) {
    }

    /**
     * Parada de una ruta (ParadaDTO). La del depósito (regreso) no tiene entregas.
     * {@code visitada}: el chofer informó que llegó (no dice nada de si la entidad recibió la entrega).
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Parada(UUID uuid, List<UUID> entregas, UUID direccion, UUID ruta, boolean visitada,
                         LocalDateTime fechaVisita) {
        public Parada(UUID uuid, List<UUID> entregas, UUID direccion, UUID ruta) {
            this(uuid, entregas, direccion, ruta, false, null);
        }

        public boolean esDeposito() {
            return entregas == null || entregas.isEmpty();
        }
    }

    /**
     * Ruta (RutaDTO) con su seguimiento: {@code siguienteParada} es a donde va el camión y
     * {@code camionDisponibleAlFinalizar} lo que informó el chofer al volver al depósito (null si todavía no).
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ruta(UUID uuid, List<Parada> paradas, CamionApi camion, LocalDate fecha, boolean iniciada,
                       boolean finalizada, UUID siguienteParada, UUID ultimaParadaVisitada,
                       Boolean camionDisponibleAlFinalizar) {
        public Ruta(UUID uuid, List<Parada> paradas, CamionApi camion, LocalDate fecha) {
            this(uuid, paradas, camion, fecha, false, false, null, null, null);
        }
    }

    /** GET /entregas/{uuid} (EntregaDTO). Estado: PENDIENTE, EN_TRASLADO, ENTREGADA o NO_RECIBIDA. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Entrega(UUID uuid, List<DonacionEnEntrega> donaciones, String razonSocial, UUID direccionEntidad,
                          String estado, Parada parada, LocalDateTime fechaLimiteConfirmacion) {
    }

    private final RestClient restClient;

    public LogisticaClient(@Value("${servicios.logistica.direccion}") String direccion,
                           @Value("${servicios.logistica.timeout:3s}") Duration timeout,
                           SesionFrontend sesiones) {
        this.restClient = DonacionesClient.crear(direccion, timeout, timeout, sesiones);
    }

    // ---------- Camiones (CamionesController) ----------

    public List<CamionApi> camiones() {
        List<CamionApi> camiones = restClient.get().uri("/camiones").retrieve()
                .body(new ParameterizedTypeReference<List<CamionApi>>() {});
        return camiones == null ? List.of()
                : camiones.stream().filter(c -> c != null && !Boolean.FALSE.equals(c.activo)).toList();
    }

    public void agregar(Map<String, Object> camion) {
        restClient.post().uri("/camiones").body(camion).retrieve().toBodilessEntity();
    }

    public void actualizar(String patente, Map<String, Object> camion) {
        restClient.put().uri("/camiones/{patente}", patente).body(camion).retrieve().toBodilessEntity();
    }

    public void darDeBaja(String patente) {
        restClient.delete().uri("/camiones/{patente}", patente).retrieve().toBodilessEntity();
    }

    // ---------- Rutas y entregas (RutasController, EntregaController) ----------

    /** GET /rutas/ruta_de_hoy: recorridos del día con sus paradas y camión. */
    public List<Ruta> rutasDeHoy() {
        List<Ruta> rutas = restClient.get().uri("/rutas/ruta_de_hoy").retrieve()
                .body(new ParameterizedTypeReference<List<Ruta>>() {});
        return rutas == null ? List.of() : rutas.stream().filter(Objects::nonNull).toList();
    }

    /** GET /rutas/{uuid}/mapa: enlace al recorrido en Google Maps. */
    public String mapaDeRuta(UUID ruta) {
        return restClient.get().uri("/rutas/{uuid}/mapa", ruta).retrieve().body(String.class);
    }

    /** GET /entregas?estado=...: entregas en ese estado (PENDIENTE, EN_TRASLADO, ENTREGADA o NO_RECIBIDA). */
    public List<Entrega> entregas(String estado) {
        List<Entrega> entregas = restClient.get().uri(b -> b.path("/entregas").queryParam("estado", estado).build())
                .retrieve().body(new ParameterizedTypeReference<List<Entrega>>() {});
        return entregas == null ? List.of() : entregas.stream().filter(Objects::nonNull).toList();
    }

    public Entrega entrega(UUID uuid) {
        return restClient.get().uri("/entregas/{uuid}", uuid).retrieve().body(Entrega.class);
    }

    /**
     * POST /entregas/{uuid}/estado/entregada: la ENTIDAD BENEFICIARIA confirma la recepción con las fotos
     * (links) de lo que recibió, sin descripción. Solo se puede el día de llegada del camión.
     * Logística no las guarda: las reenvía a donaciones, que crea el comprobante de entrega.
     */
    public void confirmarRecepcion(UUID entrega, List<String> urlsFotos) {
        restClient.post().uri("/entregas/{uuid}/estado/entregada", entrega).contentType(MediaType.APPLICATION_JSON)
                .body(urlsFotos == null ? List.of() : urlsFotos).retrieve().toBodilessEntity();
    }

    public void informarNoRecibida(UUID entrega, String justificacion) {
        restClient.post().uri("/entregas/{uuid}/estado/no_entregada", entrega).contentType(MediaType.TEXT_PLAIN)
                .body(justificacion).retrieve().toBodilessEntity();
    }

    /** GET /rutas/{uuid}/mapa/siguiente: link al tramo actual del chofer (null si la ruta ya terminó). */
    public String mapaSiguienteTramo(UUID ruta) {
        return restClient.get().uri("/rutas/{uuid}/mapa/siguiente", ruta).retrieve().body(String.class);
    }

    /** POST /rutas/{uuid}/paradas/{parada}/visitada: el chofer llegó a la siguiente parada de la ruta. */
    public void registrarParadaVisitada(UUID ruta, UUID parada) {
        restClient.post().uri("/rutas/{uuid}/paradas/{parada}/visitada", ruta, parada).retrieve().toBodilessEntity();
    }

    /** POST /rutas/{uuid}/camion/disponibilidad: de vuelta en el depósito, si el camión queda disponible. */
    public void informarDisponibilidadCamion(UUID ruta, boolean disponible) {
        restClient.post().uri(b -> b.path("/rutas/{uuid}/camion/disponibilidad").queryParam("disponible", disponible).build(ruta))
                .retrieve().toBodilessEntity();
    }

    /** POST /rutas/{uuid}/iniciar: el chofer salió a hacer el recorrido (las entregas pasan a EN_TRASLADO). */
    public void iniciarRuta(UUID ruta) {
        restClient.post().uri("/rutas/{uuid}/iniciar", ruta).retrieve().toBodilessEntity();
    }
}
