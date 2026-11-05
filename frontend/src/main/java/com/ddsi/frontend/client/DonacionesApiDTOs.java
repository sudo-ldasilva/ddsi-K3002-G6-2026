package com.ddsi.frontend.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Respuestas del servicio de donaciones (solo los campos que usa el frontend).
 * Reflejan los DTO de com.ddsi.donaciones.dto.
 */
public final class DonacionesApiDTOs {

    private DonacionesApiDTOs() {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DonacionIndependiente(UUID uuid, Long subcategoria, UUID donante, int cantidadBienes,
                                        String estadoActual, LocalDate fecha, Comprobante comprobante,
                                        UUID necesidad, UUID donacion) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Comprobante(Long id, LocalDateTime fechaHora, String camion, List<String> fotos) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Categoria(Long id, String nombre) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Subcategoria(Long id, String nombre, String unidadDeConteo, Long categoria) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EntidadBeneficiaria(UUID id, String razonSocial, String tipo, String telefono, UUID direccion) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CampaniaNecesidad(UUID uuid, String tipo, List<NecesidadIndividual> necesidades,
                                    UUID entidadBeneficiaria) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record NecesidadIndividual(UUID uuid, Long subcategoria, int cantidadNecesaria) {
    }
}
