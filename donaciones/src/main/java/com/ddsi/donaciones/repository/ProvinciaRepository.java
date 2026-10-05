package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Locacion.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProvinciaRepository extends JpaRepository<Provincia, Long> {
    List<Provincia> findByPais_Id(Integer id);
}
