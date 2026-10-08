package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.EntidadBeneficiaria.Ranking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RankingRepository extends JpaRepository<Ranking, Long> {
}
