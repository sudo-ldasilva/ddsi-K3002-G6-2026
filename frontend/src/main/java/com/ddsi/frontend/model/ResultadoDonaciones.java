package com.ddsi.frontend.model;

import java.util.List;

/**
 * Entregas realizadas (GET /entregas?estado=ENTREGADA del servicio de logística).
 * servicioNoDisponible: logística no respondió; la lista queda vacía (no hay datos de ejemplo).
 */
public record ResultadoDonaciones(List<DonacionEntregada> donaciones, boolean servicioNoDisponible) {
}
