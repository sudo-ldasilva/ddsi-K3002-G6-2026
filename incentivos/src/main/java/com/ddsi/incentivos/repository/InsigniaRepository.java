package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Incentivos.Insignia;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InsigniaRepository extends JpaRepository<Insignia, UUID> {
}
