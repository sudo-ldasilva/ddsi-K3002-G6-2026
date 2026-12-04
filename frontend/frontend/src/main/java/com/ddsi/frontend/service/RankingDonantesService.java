package com.ddsi.frontend.service;

import com.ddsi.frontend.client.DonacionesApiDTOs.Donacion;
import com.ddsi.frontend.client.DonacionesApiDTOs.DonanteApi;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.panel.Modelos.PosicionRanking;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Ranking público de donantes: se calcula solo, a partir de las donaciones registradas (GET /donaciones).
 * Lanza RestClientException si el servicio de donaciones no responde.
 */
@Service
public class RankingDonantesService {

    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es-AR"));

    private final DonacionesClient donaciones;

    public RankingDonantesService(DonacionesClient donaciones) {
        this.donaciones = donaciones;
    }

    /** Cantidad de donaciones ingresadas por donante en cada mes, del más reciente al más antiguo. */
    public Map<String, List<PosicionRanking>> rankingMensual() {
        Map<UUID, DonanteApi> donantes = new HashMap<>();
        donaciones.donantes().forEach(d -> donantes.put(d.uuid(), d));
        Map<YearMonth, Map<UUID, Long>> porMes = donaciones.donaciones().stream()
                .filter(d -> d.fecha() != null && d.donante() != null)
                .collect(Collectors.groupingBy(d -> YearMonth.from(d.fecha()), TreeMap::new,
                        Collectors.groupingBy(Donacion::donante, Collectors.counting())));
        Map<String, List<PosicionRanking>> resultado = new LinkedHashMap<>();
        new ArrayList<>(porMes.keySet()).reversed().forEach(mes -> {
            List<PosicionRanking> posiciones = porMes.get(mes).entrySet().stream()
                    .sorted(Map.Entry.<UUID, Long>comparingByValue().reversed())
                    .map(e -> {
                        DonanteApi d = donantes.get(e.getKey());
                        return new PosicionRanking(d == null ? "Donante" : d.getNombre(),
                                d == null ? "" : d.esJuridica() ? "Persona jurídica" : "Persona humana", e.getValue().intValue());
                    })
                    .toList();
            String nombre = MES.format(mes);
            resultado.put(Character.toUpperCase(nombre.charAt(0)) + nombre.substring(1), posiciones);
        });
        return resultado;
    }
}
