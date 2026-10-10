package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Locacion.Ciudad;
import com.ddsi.donaciones.domain.Locacion.Direccion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DireccionRepository extends JpaRepository<Direccion, UUID> {

    public Optional<Direccion> findByCallePrincipalAndAlturaAndNroDepartamentoAndCiudad(
        String callePrincipal,
        String altura,
        String nroDepartamento,
        Ciudad ciudad
    );

}
