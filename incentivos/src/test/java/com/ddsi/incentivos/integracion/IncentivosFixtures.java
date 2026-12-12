
package com.ddsi.incentivos.integracion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.dto.DonacionIndependienteDTO;
import com.ddsi.incentivos.dto.DonacionesPorUUIDDTO;

final class IncentivosFixtures {

    private IncentivosFixtures() { }

    static Categoria categoria(long id, String nombre,
                               Categoria siguiente, Mision... misiones) {
        Categoria categoria = new Categoria(
                nombre, new ArrayList<>(List.of(misiones)), siguiente);
        categoria.setId(id);
        return categoria;
    }

    static Donante donante(Categoria categoria, int indiceMisionActual) {
        Donante donante = new Donante(
                UUID.randomUUID(), "Ana", categoria,
                indiceMisionActual, new ArrayList<>());

        donante.agregarContacto(
                new Contacto(1L, "ana@mail.com", "MAIL"));

        return donante;
    }

    static DonacionIndependienteDTO donacionDTO(
            UUID donante, long categoriaBien) {
        return new DonacionIndependienteDTO(
                UUID.randomUUID(), donante, 1, LocalDate.now(), categoriaBien);
    }

    static DonacionesPorUUIDDTO paquete(
            Donante donante, DonacionIndependienteDTO... donaciones) {
        return new DonacionesPorUUIDDTO(
                donante.getUuid(), List.of(donaciones));
    }

    static DonacionIndependiente donacionEntidad(
            Donante donante, long categoriaBien) {
        return new DonacionIndependiente(
                UUID.randomUUID(), categoriaBien, donante, 1, false,
                LocalDate.now());
    }
}