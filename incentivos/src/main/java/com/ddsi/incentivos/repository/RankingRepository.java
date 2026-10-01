package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Incentivos.Ranking;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RankingRepository extends JpaRepository<Ranking, String> {

    public Ranking findByAnioAndMes(int anio, int mes);

}
