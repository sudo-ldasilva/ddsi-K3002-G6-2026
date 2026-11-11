package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Incentivos.Ranking;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RankingRepository extends JpaRepository<Ranking, String> {

    Optional<Ranking> findByAnioAndMes(int anio, int mes);

}
