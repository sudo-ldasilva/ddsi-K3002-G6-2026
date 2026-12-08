package com.ddsi.donaciones;

import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.dto.PersonaHumanaResponseDTO;
import com.ddsi.donaciones.mapper.Mapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** "Donante desde": la fecha de alta se registra al crear el donante y viaja en la respuesta. */
class DonanteFechaAltaTest {

    @Test
    void unDonanteNuevoTieneFechaDeAltaYLaRespuestaLaIncluye() {
        PersonaHumana donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        assertEquals(LocalDate.now(), donante.getFechaAlta());

        donante.setFechaAlta(LocalDate.of(2025, 3, 14));
        PersonaHumanaResponseDTO dto = new Mapper().toDTO(donante);

        assertEquals(LocalDate.of(2025, 3, 14), dto.getDonanteDesde());
    }

    @Test
    void sinFechaDeAltaLaRespuestaLaDejaVacia() {
        PersonaHumana donante = Fixtures.donante(UUID.randomUUID(), "ana@mail.com");
        donante.setFechaAlta(null); // donante registrado antes de que existiera el campo

        assertNull(new Mapper().toDTO(donante).getDonanteDesde());
    }
}
