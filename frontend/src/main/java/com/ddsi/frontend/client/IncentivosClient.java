package com.ddsi.frontend.client;

import com.ddsi.frontend.security.SesionFrontend;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Cliente HTTP del servicio de incentivos (por defecto http://localhost:8082): categorías, misiones, insignias y ranking.
 * URL base: servicios.incentivos.direccion (variable de entorno SERVICIOS_INCENTIVOS_DIRECCION).
 */
@Component
public class IncentivosClient {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Mision(Long id, String nombre, int cantidadNecesaria, String unidadDeMedida) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Categoria(String nombre, List<Mision> misionesACompletar,
                            Categoria categoriaSiguiente) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Insignia(LocalDate fechaCompletada, Mision mision) {
    }

    /** DonanteResponseDTO de incentivos. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DonanteIncentivos(UUID uuid, Categoria categoriaActual, int indiceMisionActual,
                                    List<Insignia> insignias, boolean mostrarInsignias) {
    }

    /** RankingResponseDTO de incentivos: ranking del último mes cerrado, ya ordenado. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ranking(int anio, int mes, List<PosicionRanking> posiciones) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PosicionRanking(int posicion, UUID uuid, String nombre, long insignias) {
    }

    private final RestClient restClient;

    public IncentivosClient(@Value("${servicios.incentivos.direccion}") String direccion,
                            @Value("${servicios.incentivos.timeout:3s}") Duration timeout,
                            SesionFrontend sesiones) {
        this.restClient = DonacionesClient.crear(direccion, timeout, timeout, sesiones);
    }

    /** GET /donantes y busca el donante (no hay GET por UUID). */
    public Optional<DonanteIncentivos> donante(UUID uuid) {
        List<DonanteIncentivos> todos = restClient.get().uri("/donantes").retrieve()
                .body(new ParameterizedTypeReference<List<DonanteIncentivos>>() {});
        return todos == null ? Optional.empty()
                : todos.stream().filter(Objects::nonNull).filter(d -> uuid.equals(d.uuid())).findFirst();
    }

    /** GET /donantes/{uuid}/mision: misión en curso. */
    public Mision misionActual(UUID uuid) {
        return restClient.get().uri("/donantes/{uuid}/mision", uuid).retrieve().body(Mision.class);
    }

    /** GET /donantes/{uuid}/insignias */
    public List<Insignia> insignias(UUID uuid) {
        List<Insignia> lista = restClient.get().uri("/donantes/{uuid}/insignias", uuid).retrieve()
                .body(new ParameterizedTypeReference<List<Insignia>>() {});
        return lista == null ? List.of() : lista;
    }

    /** GET /donantes/{uuid}/metricas: progreso en la misión actual. */
    public int progreso(UUID uuid) {
        Integer progreso = restClient.get().uri("/donantes/{uuid}/metricas", uuid).retrieve().body(Integer.class);
        return progreso == null ? 0 : progreso;
    }

    /** GET /donantes/ranking?anio=&mes=: ranking de un mes ya cerrado, que calcula y guarda incentivos. */
    public Ranking ranking(YearMonth mes) {
        return restClient.get().uri("/donantes/ranking?anio={anio}&mes={mes}", mes.getYear(), mes.getMonthValue())
                .retrieve().body(Ranking.class);
    }

    /** PATCH /donantes/{uuid}/mostrarInsignias */
    public void mostrarInsignias(UUID uuid, boolean mostrar) {
        restClient.patch().uri("/donantes/{uuid}/mostrarInsignias", uuid).body(mostrar).retrieve().toBodilessEntity();
    }
}