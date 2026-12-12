package com.ddsi.frontend.client;

import com.ddsi.frontend.security.SesionFrontend;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Cliente del servicio de logistica via GraphQL (/graphql).
 * URL base: servicios.logistica.direccion (variable de entorno SERVICIOS_LOGISTICA_DIRECCION).
 */
@Component
public class LogisticaClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CamionApi {
        public String patente;
        public double capacidadVolumen;
        public double capacidadCarga;
        public double altura;
        public boolean disponible;
        public Boolean activo;
        /** Mail del chofer asignado; null si el camión todavía no tiene chofer. */
        public String email;

        public boolean tieneChofer() {
            return email != null && !email.isBlank();
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DireccionLogistica(UUID uuid, String direccion, String ciudad, String pais, Double latitud, Double longitud) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DonacionEnEntrega(UUID uuid, String razonSocial, UUID uuidEntidad,
                                    DireccionLogistica direccionEntidad, DireccionLogistica direccionDeposito) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Parada(UUID uuid, List<Entrega> entregas, DireccionLogistica direccion, UUID ruta, boolean visitada,
                         LocalDateTime fechaVisita) {
        public Parada(UUID uuid, List<Entrega> entregas, DireccionLogistica direccion, UUID ruta) {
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

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Entrega(UUID uuid, List<DonacionEnEntrega> donaciones, String razonSocial, DireccionLogistica direccionEntidad,
                          String estado, Parada parada, LocalDateTime fechaLimiteConfirmacion) {
    }

    private static final String CAMPOS_CAMION = "patente capacidadVolumen capacidadCarga altura disponible email";
    private static final String CAMPOS_DIR = "uuid direccion ciudad pais latitud longitud";
    private static final String CAMPOS_DONACION = "uuid razonSocial uuidEntidad direccionEntidad { " + CAMPOS_DIR + " } direccionDeposito { " + CAMPOS_DIR + " }";
    private static final String CAMPOS_ENTREGA = "uuid razonSocial estado fechaLimiteConfirmacion direccionEntidad { " + CAMPOS_DIR + " } donaciones { " + CAMPOS_DONACION + " }";
    private static final String CAMPOS_RUTA = "uuid fecha iniciada finalizada siguienteParada ultimaParadaVisitada camionDisponibleAlFinalizar camion { " + CAMPOS_CAMION + " } paradas { uuid ruta visitada fechaVisita direccion { " + CAMPOS_DIR + " } entregas { " + CAMPOS_ENTREGA + " } }";

    private final RestClient restClient;
    private final ObjectMapper mapper;

    public LogisticaClient(@Value("${servicios.logistica.direccion}") String direccion,
                           @Value("${servicios.logistica.timeout:3s}") Duration timeout,
                           SesionFrontend sesiones, ObjectMapper mapper) {
        this.restClient = DonacionesClient.crear(direccion, timeout, timeout, sesiones);
        this.mapper = mapper;
    }

    private Map<String, Object> gql(String query, Map<String, Object> variables) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("query", query);
        body.put("variables", variables == null ? Map.of() : variables);
        Map<String, Object> resp = restClient.post().uri("/graphql").contentType(MediaType.APPLICATION_JSON).body(body)
                .retrieve().body(new ParameterizedTypeReference<Map<String, Object>>() {});
        if (resp == null) throw new IllegalStateException("Respuesta GraphQL vacia");
        Object errors = resp.get("errors");
        if (errors instanceof List<?> list && !list.isEmpty()) {
            Object primero = list.get(0);
            String msg = primero instanceof Map<?, ?> m && m.get("message") != null ? String.valueOf(m.get("message")) : String.valueOf(primero);
            throw new RestClientException("Error GraphQL: " + msg) {};
        }
        Object data = resp.get("data");
        if (data instanceof Map<?, ?> m) {
            @SuppressWarnings("unchecked") Map<String, Object> out = (Map<String, Object>) m;
            return out;
        }
        return Map.of();
    }

    private <T> T conv(Object valor, ParameterizedTypeReference<T> tipo) {
        if (valor == null) return null;
        return mapper.convertValue(valor, mapper.getTypeFactory().constructType(tipo.getType()));
    }

    public List<CamionApi> camiones() {
        List<CamionApi> camiones = conv(gql("query { camiones { " + CAMPOS_CAMION + " } }", null).get("camiones"),
                new ParameterizedTypeReference<List<CamionApi>>() {});
        return camiones == null ? List.of() : camiones.stream().filter(c -> c != null && !Boolean.FALSE.equals(c.activo)).toList();
    }

    public void agregar(Map<String, Object> camion) {
        gql("mutation($input: CamionInput!) { crearCamion(input: $input) { patente } }", Map.of("input", camion));
    }

    public void actualizar(String patente, Map<String, Object> camion) {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("capacidadVolumen", camion.get("capacidadVolumen"));
        input.put("capacidadCarga", camion.get("capacidadCarga"));
        input.put("altura", camion.get("altura"));
        input.put("disponible", camion.get("disponible"));
        gql("mutation($patente: String!, $input: CamionUpdateInput!) { actualizarCamion(patente: $patente, input: $input) { patente } }",
                Map.of("patente", patente, "input", input));
    }

    /** Asocia el mail del chofer al camión; con email null el camión queda sin chofer. */
    public void asignarChofer(String patente, String email) {
        Map<String, Object> variables = new LinkedHashMap<>();
        variables.put("patente", patente);
        variables.put("email", email);
        gql("mutation($patente: String!, $email: String) { asignarChofer(patente: $patente, email: $email) { patente email } }", variables);
    }

    public void darDeBaja(String patente) {
        gql("mutation($patente: String!) { eliminarCamion(patente: $patente) { patente } }", Map.of("patente", patente));
    }

    public List<Ruta> rutasDeHoy() {
        List<Ruta> rutas = conv(gql("query { rutasDeHoy { " + CAMPOS_RUTA + " } }", null).get("rutasDeHoy"),
                new ParameterizedTypeReference<List<Ruta>>() {});
        return rutas == null ? List.of() : rutas.stream().filter(Objects::nonNull).toList();
    }

    public String mapaDeRuta(UUID ruta) {
        Object v = gql("query($uuid: ID!) { mapaDeRuta(uuid: $uuid) }", Map.of("uuid", ruta.toString())).get("mapaDeRuta");
        return v == null ? null : String.valueOf(v);
    }

    public List<Entrega> entregas(String estado) {
        List<Entrega> entregas = conv(gql("query($estado: Estado) { entregas(filtro: { estado: $estado }) { " + CAMPOS_ENTREGA + " } }",
                Map.of("estado", estado)).get("entregas"), new ParameterizedTypeReference<List<Entrega>>() {});
        return entregas == null ? List.of() : entregas.stream().filter(Objects::nonNull).toList();
    }

    public Entrega entrega(UUID uuid) {
        return conv(gql("query($uuid: ID!) { entrega(uuid: $uuid) { " + CAMPOS_ENTREGA + " } }", Map.of("uuid", uuid.toString())).get("entrega"),
                new ParameterizedTypeReference<Entrega>() {});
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
    public void cargarFoto(UUID entrega, String urlFoto) {
        gql("mutation($uuid: ID!, $foto: String!) { registrarFotoEntrega(uuid: $uuid, foto: $foto) { uuid } }",
                Map.of("uuid", entrega.toString(), "foto", urlFoto));
    }

    public void marcarEntregada(UUID entrega) {
        gql("mutation($uuid: ID!) { registrarEntregaExitosa(uuid: $uuid) { uuid } }", Map.of("uuid", entrega.toString()));
    }

    public void marcarNoEntregada(UUID entrega, String justificacion) {
        gql("mutation($uuid: ID!, $justificacion: String!) { registrarEntregaFallida(uuid: $uuid, justificacion: $justificacion) { uuid } }",
                Map.of("uuid", entrega.toString(), "justificacion", justificacion));
    }

    public void iniciarRuta(UUID ruta) {
        gql("mutation($uuid: ID!) { iniciarRuta(uuid: $uuid) { uuid } }", Map.of("uuid", ruta.toString()));
    }
}
