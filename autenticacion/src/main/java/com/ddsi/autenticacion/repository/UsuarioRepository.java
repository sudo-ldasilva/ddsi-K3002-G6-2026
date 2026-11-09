package com.ddsi.autenticacion.repository;

import com.ddsi.autenticacion.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByKeycloakId(String keycloakId);

    boolean existsByEmail(String email);
}
