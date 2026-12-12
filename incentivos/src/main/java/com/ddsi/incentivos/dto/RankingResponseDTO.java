package com.ddsi.incentivos.dto;

import java.util.List;
import java.util.UUID;

/**
 * Ranking mensual de donantes (GET /donantes/ranking): el mes al que corresponde y, en orden,
 * cada donante con la cantidad de insignias que obtuvo en ese mes.
 */
public record RankingResponseDTO(int anio, int mes, List<Posicion> posiciones) {

    public record Posicion(int posicion, UUID uuid, String nombre, long insignias) {
    }
}
