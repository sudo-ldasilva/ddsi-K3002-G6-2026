package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Incentivos.Ranking;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;

@Repository
public class RankingRepository {

    private ArrayList<Ranking> rankings;

    public RankingRepository() {
        this.rankings = new ArrayList<>();
    }

    public ArrayList<Ranking> getRankings() {
        return rankings;
    }

    public Ranking getRanking(int mes, int año) {
        return rankings.stream().filter(r -> r.getMes() == mes && r.getAño() == año).findFirst().orElse(null);
    }

    public void guardarRanking(Ranking r) {
        this.rankings.add(r);
    }

    public Ranking eliminarMision(int mes, int año) {
        Ranking eliminada = this.getRanking(mes, año);
        return rankings.remove(eliminada) ? eliminada : null;
    }
}
