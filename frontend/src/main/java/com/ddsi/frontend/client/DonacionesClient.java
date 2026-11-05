package com.ddsi.frontend.client;

import com.ddsi.frontend.client.DonacionesApiDTOs.CampaniaNecesidad;
import com.ddsi.frontend.client.DonacionesApiDTOs.Categoria;
import com.ddsi.frontend.client.DonacionesApiDTOs.DonacionIndependiente;
import com.ddsi.frontend.client.DonacionesApiDTOs.EntidadBeneficiaria;
import com.ddsi.frontend.client.DonacionesApiDTOs.Subcategoria;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Cliente HTTP del servicio de donaciones. La URL base se configura con
 * servicios.donaciones.direccion (variable de entorno SERVICIOS_DONACIONES_DIRECCION).
 * Cualquier error de red o HTTP se propaga como RestClientException.
 */
@Component
public class DonacionesClient {

    private final RestClient restClient;
    /** Cliente con más tiempo de lectura para la importación masiva de CSV. */
    private final RestClient restClientCarga;

    public DonacionesClient(@Value("${servicios.donaciones.direccion}") String direccion,
                            @Value("${servicios.donaciones.timeout:3s}") Duration timeout,
                            @Value("${servicios.donaciones.timeout-carga-csv:5m}") Duration timeoutCarga) {
        this.restClient = crear(direccion, timeout, timeout);
        this.restClientCarga = crear(direccion, timeout, timeoutCarga);
    }

    private static RestClient crear(String direccion, Duration conexion, Duration lectura) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(conexion);
        requestFactory.setReadTimeout(lectura);
        return RestClient.builder()
                .baseUrl(direccion)
                .requestFactory(requestFactory)
                .build();
    }

    public List<DonacionIndependiente> donacionesIndependientes(boolean asignadas) {
        return lista("/donaciones/independientes?asignadas={asignadas}",
                new ParameterizedTypeReference<>() {}, asignadas);
    }

    public List<Categoria> categorias() {
        return lista("/categorias", new ParameterizedTypeReference<>() {});
    }

    public List<Subcategoria> subcategorias(Long categoriaId) {
        return lista("/categorias/{id}/subcategorias", new ParameterizedTypeReference<>() {}, categoriaId);
    }

    public List<EntidadBeneficiaria> entidadesBeneficiarias() {
        return lista("/entidadesBeneficiarias", new ParameterizedTypeReference<>() {});
    }

    public List<CampaniaNecesidad> necesidadesDeEntidad(UUID entidad) {
        return lista("/entidadesBeneficiarias/{uuid}/necesidades", new ParameterizedTypeReference<>() {}, entidad);
    }

    /** Resultado de POST /donantes/cargaCsv (ResultadoCarga del servicio de donaciones). */
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    public static class ResultadoCargaCsv {
        public int filasLeidas;
        public int nuevos;
        public int actualizados;
        public int repetidosEnArchivo;
        public List<String> errores = List.of();
    }

    /** Envía el CSV de donantes al servicio de donaciones para que los importe. */
    public ResultadoCargaCsv cargarDonantesCsv(String nombreArchivo, byte[] contenido) {
        org.springframework.util.LinkedMultiValueMap<String, Object> partes = new org.springframework.util.LinkedMultiValueMap<>();
        partes.add("archivo", new org.springframework.core.io.ByteArrayResource(contenido) {
            @Override
            public String getFilename() {
                return nombreArchivo;
            }
        });
        return restClientCarga.post().uri("/donantes/cargaCsv")
                .contentType(org.springframework.http.MediaType.MULTIPART_FORM_DATA)
                .body(partes)
                .retrieve()
                .body(ResultadoCargaCsv.class);
    }

    private <T> List<T> lista(String uri, ParameterizedTypeReference<List<T>> tipo, Object... variables) {
        List<T> respuesta = restClient.get().uri(uri, variables).retrieve().body(tipo);
        return respuesta == null ? List.of() : respuesta.stream().filter(Objects::nonNull).toList();
    }
}
