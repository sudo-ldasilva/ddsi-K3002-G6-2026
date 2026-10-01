package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Incentivos.Mision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MisionRepository extends JpaRepository<Mision, String> {
}
