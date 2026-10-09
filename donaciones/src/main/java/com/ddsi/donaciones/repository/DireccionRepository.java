package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Locacion.Ciudad;
import com.ddsi.donaciones.domain.Locacion.Direccion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DireccionRepository extends JpaRepository<Direccion, UUID> {

    public Optional<Direccion> findByCallePrincipalAndCalleEntre1AndCalleEntre2AndAlturaAndNroDepartamentoAndCiudad(
        String callePrincipal,
        String calleEntre1,
        String calleEntre2,
        String altura,
        String nroDepartamento,
        Ciudad ciudad
    );

}
