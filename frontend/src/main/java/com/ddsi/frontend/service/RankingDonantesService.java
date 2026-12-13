package com.ddsi.frontend.service;

import com.ddsi.frontend.client.IncentivosClient;
import com.ddsi.frontend.client.IncentivosClient.Ranking;
import com.ddsi.frontend.panel.Modelos.PosicionRanking;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Ranking público de donantes: lo calcula y lo guarda el servicio de incentivos (GET /donantes/ranking);
 * el front solo lo muestra. Solo hay ranking de meses ya cerrados.
 * Lanza RestClientException si el servicio de incentivos no responde.
 */
@Service
public class RankingDonantesService {

    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-AR"));

    private final IncentivosClient incentivos;

    public RankingDonantesService(IncentivosClient incentivos) {
        this.incentivos = incentivos;
    }

    /** El mes anterior al actual: el mes en curso todavía no terminó y la gente sigue donando. */
    public YearMonth ultimoMesCerrado() {
        return YearMonth.now().minusMonths(1);
    }

    /** Solo hay ranking de meses anteriores al mes actual (incentivos rechaza el resto). */
    public boolean estaCerrado(YearMonth mes) {
        return mes.isBefore(YearMonth.now());
    }

    /** Ranking del mes, en el orden que lo devuelve incentivos. */
    public List<PosicionRanking> ranking(YearMonth mes) {
        Ranking ranking = incentivos.ranking(mes);
        if (ranking == null || ranking.posiciones() == null) return List.of();
        return ranking.posiciones().stream()
                .filter(Objects::nonNull)
                .map(p -> new PosicionRanking(p.nombre() == null ? "Donante" : p.nombre(), "", (int) p.insignias()))
                .toList();
    }

    /** "Noviembre 2026". */
    public static String nombre(YearMonth mes) {
        return capitalizar(MES.format(mes));
    }

    private static String capitalizar(String texto) {
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}