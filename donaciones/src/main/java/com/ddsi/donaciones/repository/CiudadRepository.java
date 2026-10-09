package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Locacion.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CiudadRepository extends JpaRepository<Ciudad, Long> {
    public List<Ciudad> findByProvincia_Id(Long id);
}
