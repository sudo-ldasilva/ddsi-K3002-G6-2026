package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DonacionRepository extends JpaRepository<DonacionIndependiente, UUID> {
}
