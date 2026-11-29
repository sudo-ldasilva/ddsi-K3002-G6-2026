package com.ddsi.logistica.graphql.input;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.ddsi.logistica.errors.FiltroInvalidoException;

/**
 * Todos los campos son opcionales. Las fechas viajan como String ISO-8601 (yyyy-MM-dd).
 * "fecha" (día exacto) no se puede combinar con fechaDesde/fechaHasta.
 */
public record RutaFiltro(
        String fecha,
        String fechaDesde,
        String fechaHasta,
        String patente) {

    public LocalDate desde() {
        validarCombinacion();
        return parsear(fecha != null ? fecha : fechaDesde, fecha != null ? "fecha" : "fechaDesde");
    }

    public LocalDate hasta() {
        validarCombinacion();
        return parsear(fecha != null ? fecha : fechaHasta, fecha != null ? "fecha" : "fechaHasta");
    }

    private void validarCombinacion() {
        if (fecha != null && (fechaDesde != null || fechaHasta != null)) {
            throw new FiltroInvalidoException("'fecha' no se puede combinar con 'fechaDesde' o 'fechaHasta'");
        }
    }

    private static LocalDate parsear(String valor, String campo) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return LocalDate.parse(valor.trim());
        } catch (DateTimeParseException e) {
            throw new FiltroInvalidoException("'" + campo + "' debe tener formato yyyy-MM-dd");
        }
    }
}
