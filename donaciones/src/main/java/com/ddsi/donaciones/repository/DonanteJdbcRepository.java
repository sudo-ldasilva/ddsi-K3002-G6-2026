package com.ddsi.donaciones.repository;

import java.sql.Types;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Locacion.Contacto;

@Repository
public class DonanteJdbcRepository {

    private static final int TAMANIO_LOTE = 1000;

    // Si el email ya existe se actualizan sólo los datos que trae el CSV
    // (documento y nombre). No se pisan edad/género/rubro/etc. ni el tipo de persona.
    private static final String UPSERT_DONANTE = """
            INSERT INTO donante (email, tipo_persona, tipo_documento, documento, nombre,
                                 edad, genero, tipo_persona_juridica, rubro)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (email) DO UPDATE SET
                tipo_documento = EXCLUDED.tipo_documento,
                documento      = EXCLUDED.documento,
                nombre         = EXCLUDED.nombre,
                updated_at     = now()
            """;

    private static final String INSERT_CONTACTO = """
            INSERT INTO donante_contacto (donante_email, tipo, direccion)
            VALUES (?, ?, ?)
            ON CONFLICT (donante_email, tipo, direccion) DO NOTHING
            """;

    private final JdbcTemplate jdbc;

    public DonanteJdbcRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Set<String> emailsExistentes() {
        return new HashSet<>(jdbc.queryForList("SELECT email FROM donante", String.class));
    }

    /**
     * Inserta o actualiza todos los donantes en una única transacción:
     * o se guarda todo el archivo o no se guarda nada.
     * Los donantes no deben repetir email entre sí (el que llama deduplica).
     */
    @Transactional
    public void guardarTodos(Collection<Donante> donantes) {
        jdbc.batchUpdate(UPSERT_DONANTE, donantes, TAMANIO_LOTE, (ps, d) -> {
            ps.setString(1, d.getMail());
            ps.setString(3, d.getDocumento().getTipoDocumento().name());
            ps.setString(4, d.getDocumento().getNumeroDocumento());

            if (d instanceof PersonaHumana h) {
                ps.setString(2, "HUMANA");
                ps.setString(5, h.getNombreYApellido());
                ps.setInt(6, h.getEdad());
                ps.setString(7, h.getGenero().name());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
            } else if (d instanceof PersonaJuridica j) {
                ps.setString(2, "JURIDICA");
                ps.setString(5, j.getRazonSocial());
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.VARCHAR);
                ps.setObject(8, j.getTipo() == null ? null : j.getTipo().name(), Types.VARCHAR);
                ps.setObject(9, j.getRubro(), Types.VARCHAR);
            } else {
                throw new IllegalArgumentException("Tipo de donante no soportado: " + d.getClass());
            }
        });

        List<String[]> contactos = new ArrayList<>();
        for (Donante d : donantes) {
            for (Contacto c : d.getMediosDeContacto()) {
                contactos.add(new String[] { d.getMail(), c.getTipoContacto().toLowerCase(), c.getDireccion() });
            }
        }

        jdbc.batchUpdate(INSERT_CONTACTO, contactos, TAMANIO_LOTE, (ps, fila) -> {
            ps.setString(1, fila[0]);
            ps.setString(2, fila[1]);
            ps.setString(3, fila[2]);
        });
    }
}
