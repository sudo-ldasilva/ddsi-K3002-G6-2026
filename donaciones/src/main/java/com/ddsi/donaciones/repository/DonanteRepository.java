package com.ddsi.donaciones.repository;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional
public interface DonanteRepository extends JpaRepository<Donante, UUID> {

    Optional<Donante> findByIdAndActivoTrue(UUID uuid);
    List<Donante> findByActivo(Boolean activo);
    // Optional<Donante> findByIdAndActivoTrue(UUID uuid);
    boolean existsByMailAndActivoTrue(String mail);

    boolean existsByMail(String mail);

    @Query("""
    SELECT dona
    FROM Donacion d
    RIGHT JOIN d.donante dona
    GROUP BY dona
    HAVING MAX(d.fecha) IS NULL OR MAX(d.fecha) < :fechaLimite
    """)
    List<Donante> buscarDonantesQueNoDonanDesde(@Param("fechaLimite") LocalDate fechaLimite);

    Optional<Donante> findByDocumento_TipoDocumentoAndDocumento_NumeroDocumento(TipoDocumento tipo, String numero);
    Optional<Donante> findByMail(String mail);
}
