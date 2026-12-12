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

    /** Cantidad de meses cerrados que se ofrecen en el selector. */
    static final int MESES_EN_SELECTOR = 12;

    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-AR"));

    private final IncentivosClient incentivos;

    public RankingDonantesService(IncentivosClient incentivos) {
        this.incentivos = incentivos;
    }

    /** Últimos meses cerrados, del más reciente al más antiguo (el mes en curso no tiene ranking todavía). */
    public List<YearMonth> mesesCerrados() {
        YearMonth ultimoCerrado = YearMonth.now().minusMonths(1);
        List<YearMonth> meses = new ArrayList<>();
        for (int i = 0; i < MESES_EN_SELECTOR; i++) meses.add(ultimoCerrado.minusMonths(i));
        return meses;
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
        String nombre = MES.format(mes);
        return Character.toUpperCase(nombre.charAt(0)) + nombre.substring(1);
    }
}