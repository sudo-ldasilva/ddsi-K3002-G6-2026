package com.ddsi.donaciones.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import com.ddsi.donaciones.repository.RankingRepository;
import org.springframework.stereotype.Service;

@Service
public class Rankeador {
    private final List<AlgoritmoSeleccion> algoritmos;
    private final GestorDonaciones gestorDonaciones;
    private final RankingRepository rankingRepository;

    public Rankeador(List<AlgoritmoSeleccion> algoritmos, GestorDonaciones gestorDonaciones, RankingRepository rankingRepository) {
        this.algoritmos = algoritmos;
        this.gestorDonaciones = gestorDonaciones;
        this.rankingRepository = rankingRepository;
    }

    public List<Ranking> generarRankings(UUID uuidDonacionIndependiente) {
        //comparo los rankings
        ArrayList<Ranking> rankings = algoritmos.stream()
                                                .map(a -> a.generarRanking(gestorDonaciones.getDonacionIndependienteByUUID(uuidDonacionIndependiente)))
                                                .collect(Collectors.toCollection(ArrayList::new));

        ArrayList<CampaniaNecesidad> campaniasCompartidas = new ArrayList<>(
            rankings.stream()
                    .map(Ranking::getCampanias)
                    .reduce(
                        rankings.getFirst().getCampanias(),
                        (x, y ) -> x.stream()
                                    .filter(y::contains)
                                    .collect(Collectors.toCollection(ArrayList::new))
                    )
        );

        if(!campaniasCompartidas.isEmpty()) {
            String algoritmo = "final";
            Ranking ranking = new Ranking(algoritmo, campaniasCompartidas);
            rankingRepository.save(ranking);
            ArrayList<Ranking> rankingCompartido = new ArrayList<>();
            rankingCompartido.add(ranking);
            return rankingCompartido;
        }
        return rankings;
    }
}
