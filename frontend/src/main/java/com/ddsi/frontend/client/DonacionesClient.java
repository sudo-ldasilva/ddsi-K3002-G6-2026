package com.ddsi.frontend.client;

import com.ddsi.frontend.client.DonacionesApiDTOs.*;
import com.ddsi.frontend.security.SesionFrontend;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Cliente HTTP del servicio de donaciones (por defecto http://localhost:8080).
 * URL base: servicios.donaciones.direccion (variable de entorno SERVICIOS_DONACIONES_DIRECCION).
 * Cualquier error de red o HTTP se propaga como RestClientException.
 */
@Component
public class DonacionesClient {

    private final RestClient restClient;
    /** Cliente con más tiempo de lectura para la importación masiva de CSV. */
    private final RestClient restClientCarga;

    public DonacionesClient(@Value("${servicios.donaciones.direccion}") String direccion,
                            @Value("${servicios.donaciones.timeout:3s}") Duration timeout,
                            @Value("${servicios.donaciones.timeout-carga-csv:5m}") Duration timeoutCarga,
                            SesionFrontend sesiones) {
        this.restClient = crear(direccion, timeout, timeout, sesiones);
        this.restClientCarga = crear(direccion, timeout, timeoutCarga, sesiones);
    }

    /** Cliente con java.net.http (soporta PATCH, que usa incentivos) y tiempos de espera acotados. */
    static RestClient crear(String direccion, Duration conexion, Duration lectura) {
        return crear(direccion, conexion, lectura, new ClientHttpRequestInterceptor[0]);
    }

    /** Igual que {@link #crear(String, Duration, Duration)} pero agrega interceptores (por ejemplo, el Bearer). */
    static RestClient crear(String direccion, Duration conexion, Duration lectura,
                            ClientHttpRequestInterceptor... interceptores) {
        java.net.http.HttpClient http = java.net.http.HttpClient.newBuilder().connectTimeout(conexion).build();
        org.springframework.http.client.JdkClientHttpRequestFactory requestFactory = new org.springframework.http.client.JdkClientHttpRequestFactory(http);
        requestFactory.setReadTimeout(lectura);
        RestClient.Builder builder = RestClient.builder().baseUrl(direccion).requestFactory(requestFactory);
        if (interceptores != null) {
            for (ClientHttpRequestInterceptor interceptor : interceptores) {
                if (interceptor != null) builder.requestInterceptor(interceptor);
            }
        }
        return builder.build();
    }

    // ---------- Donaciones (DonacionController) ----------

    /** GET /donaciones */
    public List<Donacion> donaciones() {
        return lista("/donaciones", new ParameterizedTypeReference<>() {});
    }

    /** POST /donaciones: registra el ingreso de una donación al depósito. */
    public Donacion registrarDonacion(DonacionPedido pedido) {
        return restClient.post().uri("/donaciones").body(pedido).retrieve().body(Donacion.class);
    }

    /** GET /donaciones/independientes?asignadas= */
    public List<DonacionIndependiente> donacionesIndependientes(boolean asignadas) {
        return lista("/donaciones/independientes?asignadas={asignadas}", new ParameterizedTypeReference<>() {}, asignadas);
    }

    /** Todas las donaciones independientes (asignadas y sin asignar). */
    public List<DonacionIndependiente> todasLasIndependientes() {
        List<DonacionIndependiente> todas = new java.util.ArrayList<>(donacionesIndependientes(false));
        todas.addAll(donacionesIndependientes(true));
        return todas;
    }

    /** GET /donaciones/independientes/{uuid} */
    public DonacionIndependiente donacionIndependiente(UUID uuid) {
        return restClient.get().uri("/donaciones/independientes/{uuid}", uuid).retrieve().body(DonacionIndependiente.class);
    }

    // ---------- Catálogo (CategoriaController, BienController) ----------

    public List<Categoria> categorias() {
        return lista("/categorias", new ParameterizedTypeReference<>() {});
    }

    public List<Subcategoria> subcategorias(Long categoriaId) {
        return lista("/categorias/{id}/subcategorias", new ParameterizedTypeReference<>() {}, categoriaId);
    }

    public List<Bien> bienes() {
        return lista("/bienes", new ParameterizedTypeReference<>() {});
    }

    // ---------- Donantes (DonanteController, CargaDonanteController) ----------

    public List<DonanteApi> donantes() {
        return lista("/donantes", new ParameterizedTypeReference<>() {});
    }

    /** GET /donantes/{uuid} */
    public DonanteDetalle donante(UUID uuid) {
        return restClient.get().uri("/donantes/{uuid}", uuid).retrieve().body(DonanteDetalle.class);
    }

    /** GET /donantes/{uuid}/contactos */
    public List<Contacto> contactos(UUID donante) {
        return lista("/donantes/{uuid}/contactos", new ParameterizedTypeReference<>() {}, donante);
    }

    /** DELETE /donantes/{uuid}/datos: anonimiza los datos personales del donante. */
    public void eliminarDatosDonante(UUID donante) {
        restClient.delete().uri("/donantes/{uuid}/datos", donante).retrieve().toBodilessEntity();
    }

    /** POST /donantes/humanos */
    public DonanteApi crearPersonaHumana(PersonaHumanaPedido pedido) {
        return restClient.post().uri("/donantes/humanos").body(pedido).retrieve().body(DonanteApi.class);
    }

    /** POST /donantes/juridicos */
    public DonanteApi crearPersonaJuridica(PersonaJuridicaPedido pedido) {
        return restClient.post().uri("/donantes/juridicos").body(pedido).retrieve().body(DonanteApi.class);
    }

    /** POST /donantes/{uuid}/contactos */
    public void agregarContacto(UUID donante, ContactoPedido contacto) {
        restClient.post().uri("/donantes/{uuid}/contactos", donante).body(contacto).retrieve().toBodilessEntity();
    }

    /** Resultado de POST /donantes/cargaCsv (ResultadoCarga del servicio de donaciones). */
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public static class ResultadoCargaCsv {
        public int filasLeidas;
        public int nuevos;
        public int actualizados;
        public int repetidosEnArchivo;
        public List<String> errores = List.of();
        /** Donantes procesados (nuevos y actualizados): el panel crea con ellos los usuarios en autenticación. */
        public List<DonanteCargado> donantes = List.of();
        /** Los completa el panel de administración tras crear los usuarios (no vienen del servicio de donaciones). */
        public int usuariosCreados;
        public int usuariosExistentes;
        public List<String> usuariosConError = List.of();
    }

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public record DonanteCargado(UUID id, String email, String nombre, boolean nuevo) {
    }

    /** POST /donantes/cargaCsv: envía el CSV de donantes para que el servicio los importe. */
    public ResultadoCargaCsv cargarDonantesCsv(String nombreArchivo, byte[] contenido, UUID importId) {
        LinkedMultiValueMap<String, Object> partes = new LinkedMultiValueMap<>();
        partes.add("archivo", new ByteArrayResource(contenido) {
            @Override
            public String getFilename() {
                return nombreArchivo;
            }
        });
        if (importId != null) partes.add("importId", importId.toString());
        return restClientCarga.post().uri("/donantes/cargaCsv")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(partes)
                .retrieve()
                .body(ResultadoCargaCsv.class);
    }

    /** Avance de una importación de CSV en curso (GET /donantes/cargaCsv/progreso/{importId}). */
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public static class ProgresoCargaCsv {
        public int procesadas;
        public int total;
        public String estado;
    }

    /** GET /donantes/cargaCsv/progreso/{importId} */
    public ProgresoCargaCsv progresoCargaCsv(UUID importId) {
        return restClient.get().uri("/donantes/cargaCsv/progreso/{importId}", importId)
                .retrieve().body(ProgresoCargaCsv.class);
    }

    // ---------- Entidades beneficiarias y necesidades ----------

    public List<EntidadBeneficiaria> entidadesBeneficiarias() {
        return lista("/entidadesBeneficiarias", new ParameterizedTypeReference<>() {});
    }

    /** GET /entidadesBeneficiarias/{uuid} (404 EntidadBeneficiariaNotFoundException si no existe) */
    public EntidadBeneficiaria entidadBeneficiaria(UUID uuid) {
        return restClient.get().uri("/entidadesBeneficiarias/{uuid}", uuid).retrieve().body(EntidadBeneficiaria.class);
    }

    /** DELETE /entidadesBeneficiarias/{uuid}/datos: anonimiza los datos personales de la entidad. */
    public void eliminarDatosEntidad(UUID entidad) {
        restClient.delete().uri("/entidadesBeneficiarias/{uuid}/datos", entidad).retrieve().toBodilessEntity();
    }

    /** Página de GET /entidadesBeneficiarias/{uuid}/donacionesAsignadas (Page de Spring: solo se lee el contenido). */
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    record PaginaDonaciones(List<DonacionIndependiente> content) {
    }

    /**
     * GET /entidadesBeneficiarias/{uuid}/donacionesAsignadas: todas las donaciones asignadas a necesidades de la
     * entidad, de la más nueva a la más vieja (recorre las páginas hasta que una viene incompleta).
     */
    public List<DonacionIndependiente> donacionesAsignadasAEntidad(UUID entidad) {
        final int tamanio = 100;
        List<DonacionIndependiente> todas = new java.util.ArrayList<>();
        for (int pagina = 0; pagina < 100; pagina++) {
            PaginaDonaciones respuesta = restClient.get()
                    .uri("/entidadesBeneficiarias/{uuid}/donacionesAsignadas?page={p}&size={s}", entidad, pagina, tamanio)
                    .retrieve().body(PaginaDonaciones.class);
            List<DonacionIndependiente> contenido = respuesta == null || respuesta.content() == null ? List.of() : respuesta.content();
            contenido.stream().filter(Objects::nonNull).forEach(todas::add);
            if (contenido.size() < tamanio) break;
        }
        return todas;
    }

    /** GET /entidadesBeneficiarias/{uuid}/necesidades */
    public List<CampaniaNecesidad> necesidadesDeEntidad(UUID entidad) {
        return lista("/entidadesBeneficiarias/{uuid}/necesidades", new ParameterizedTypeReference<>() {}, entidad);
    }

    /** POST /entidadesBeneficiarias/{uuid}/necesidadesExtraordinarias */
    public void registrarNecesidad(UUID entidad, CampaniaPedido pedido) {
        restClient.post().uri("/entidadesBeneficiarias/{uuid}/necesidadesExtraordinarias", entidad)
                .body(pedido).retrieve().toBodilessEntity();
    }

    /** GET /entidadesBeneficiarias/{uuid}/necesidadesRecurrentes */
    public List<CampaniaRecurrente> necesidadesRecurrentesDeEntidad(UUID entidad) {
        return lista("/entidadesBeneficiarias/{uuid}/necesidadesRecurrentes", new ParameterizedTypeReference<>() {}, entidad);
    }

    /** POST /entidadesBeneficiarias/{uuid}/necesidadesRecurrentes: crea la campaña y su primer período. */
    public void registrarNecesidadRecurrente(UUID entidad, CampaniaRecurrentePedido pedido) {
        restClient.post().uri("/entidadesBeneficiarias/{uuid}/necesidadesRecurrentes", entidad)
                .body(pedido).retrieve().toBodilessEntity();
    }

    /** GET /campaniasNecesidadRecurrente/{uuid} */
    public CampaniaRecurrente campaniaRecurrente(UUID campania) {
        return restClient.get().uri("/campaniasNecesidadRecurrente/{uuid}", campania).retrieve().body(CampaniaRecurrente.class);
    }

    /** PUT /campaniasNecesidadRecurrente/{uuid}: reemplaza período, descripción, necesidades base y estado. */
    public void actualizarCampaniaRecurrente(UUID campania, CampaniaRecurrentePedido pedido) {
        restClient.put().uri("/campaniasNecesidadRecurrente/{uuid}", campania)
                .body(pedido).retrieve().toBodilessEntity();
    }

    /** DELETE /campaniasNecesidad/{uuid}: desactiva (elimina) una campaña de necesidad. */
    public void eliminarCampania(UUID campania) {
        restClient.delete().uri("/campaniasNecesidad/{uuid}", campania).retrieve().toBodilessEntity();
    }

    /** GET /rankingNecesidades/{donación}: campañas sugeridas para una donación sin asignar. */
    public List<Ranking> rankingNecesidades(UUID donacionIndependiente) {
        return lista("/rankingNecesidades/{uuid}", new ParameterizedTypeReference<>() {}, donacionIndependiente);
    }

    /** POST /campaniasNecesidad/{campaña}/asignaciones/{donación}: asigna la entidad final. */
    public void asignar(UUID campania, UUID donacionIndependiente) {
        restClient.post().uri("/campaniasNecesidad/{campania}/asignaciones/{donacion}", campania, donacionIndependiente)
                .retrieve().toBodilessEntity();
    }

    /** POST /donaciones/independientes/{uuid}/estado_vencido */
    public void marcarVencida(UUID uuid) {
        restClient.post().uri("/donaciones/independientes/{uuid}/estado_vencido", uuid).retrieve().toBodilessEntity();
    }

    // ---------- Ubicaciones (DireccionController) ----------

    public Direccion direccion(UUID uuid) {
        return restClient.get().uri("/direcciones/{uuid}", uuid).retrieve().body(Direccion.class);
    }

    public Ciudad ciudad(Long id) {
        return restClient.get().uri("/ciudades/{id}", id).retrieve().body(Ciudad.class);
    }

    public List<Pais> paises() {
        return lista("/paises", new ParameterizedTypeReference<>() {});
    }

    public List<Provincia> provincias(Integer pais) {
        return lista("/paises/{id}/provincias", new ParameterizedTypeReference<>() {}, pais);
    }

    public List<Ciudad> ciudades(Long provincia) {
        return lista("/provincias/{id}/ciudades", new ParameterizedTypeReference<>() {}, provincia);
    }

    private <T> List<T> lista(String uri, ParameterizedTypeReference<List<T>> tipo, Object... variables) {
        List<T> respuesta = restClient.get().uri(uri, variables).retrieve().body(tipo);
        return respuesta == null ? List.of() : respuesta.stream().filter(Objects::nonNull).toList();
    }
}
