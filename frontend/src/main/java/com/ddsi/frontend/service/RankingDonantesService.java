package com.ddsi.frontend.service;

import com.ddsi.frontend.client.IncentivosClient;
import com.ddsi.frontend.client.IncentivosClient.Ranking;
import com.ddsi.frontend.panel.Modelos.PosicionRanking;
import org.springframework.stereotype.Service;

import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

/**
 * Ranking público de donantes: lo calcula y lo guarda el servicio de incentivos (GET /donantes/ranking);
 * el front solo lo muestra. Solo hay ranking de meses ya cerrados.
 * Lanza RestClientException si el servicio de incentivos no responde.
 */
@Service
public class RankingDonantesService {

    /** Cantidad de años que se ofrecen en el selector, empezando por el del último mes cerrado. */
    static final int ANIOS_EN_SELECTOR = 5;

    private static final Locale ES = Locale.forLanguageTag("es-AR");
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMMM yyyy", ES);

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

    /** Años del selector, del más reciente al más antiguo. */
    public List<Integer> aniosDisponibles() {
        int ultimo = ultimoMesCerrado().getYear();
        List<Integer> anios = new ArrayList<>();
        for (int i = 0; i < ANIOS_EN_SELECTOR; i++) anios.add(ultimo - i);
        return anios;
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

    /** 11 -> "Noviembre". */
    public static String nombreMes(int mes) {
        return capitalizar(Month.of(mes).getDisplayName(TextStyle.FULL_STANDALONE, ES));
    }

    private static String capitalizar(String texto) {
        return Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }
}