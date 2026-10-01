package com.ddsi.incentivos.repository;

import com.ddsi.incentivos.domain.Incentivos.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, String> {
}
