package com.ddsi.donaciones;

import static org.mockito.Mockito.mock;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.ddsi.donaciones.domain.Donacion.Bien;
import com.ddsi.donaciones.domain.Donacion.BienDonado;
import com.ddsi.donaciones.domain.Donacion.Categoria;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.EstadoDonacion;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Genero;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidadExtraordinaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadIndividual;
import com.ddsi.donaciones.domain.Locacion.Ciudad;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Locacion.Pais;
import com.ddsi.donaciones.domain.Locacion.Provincia;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import com.ddsi.donaciones.domain.Representante.Representante;

/**
 * Objetos de dominio de ejemplo para los tests de integración.
 * Los ids que normalmente asigna la base de datos se setean a mano.
 */
final class Fixtures {

    private Fixtures() { }

    static Direccion direccion(String calle, String altura) {
        Ciudad ciudad = new Ciudad(1L, "CABA", new Provincia(1L, "Buenos Aires", new Pais(1, "Argentina")));
        Direccion direccion = new Direccion(calle, "Entre 1", "Entre 2", altura, "1A", ciudad);
        direccion.setLatitud(-34.6f);
        direccion.setLongitud(-58.4f);
        return direccion;
    }

    static Subcategoria subcategoria(long id, String nombre, boolean esPerecedero, boolean esUsable) {
        Categoria categoria = new Categoria("Cat " + nombre, new ArrayList<>(), esPerecedero, esUsable);
        categoria.setId(id);
        Subcategoria subcategoria = new Subcategoria(nombre, "unidad", categoria);
        subcategoria.setId(id);
        return subcategoria;
    }

    static Bien bien(long id, Subcategoria subcategoria) {
        Bien bien = new Bien("Bien " + subcategoria.getNombre(), null, subcategoria, 2.0, 1.0, true);
        bien.setId(id);
        return bien;
    }

    static PersonaHumana donante(UUID uuid, String mail) {
        Contacto contactoMail = new Contacto(mail, TipoContacto.MAIL);
        PersonaHumana donante = new PersonaHumana(
                mail,
                new Documento(TipoDocumento.DNI, "30111222"),
                "Ana Gomez",
                30,
                Genero.FEMENINO,
                direccion("Calle Falsa", "123"),
                contactoMail,
                new ArrayList<>(List.of(contactoMail)));
        donante.setUuid(uuid);
        return donante;
    }

    static EntidadBeneficiaria entidad(String razonSocial, String telefono) {
        EntidadBeneficiaria entidad = new EntidadBeneficiaria(
                razonSocial, "Comedor", telefono,
                direccion("Av. Siempreviva", "742"),
                new ArrayList<>(List.of(mock(Representante.class))));
        entidad.setUuid(UUID.randomUUID());
        return entidad;
    }

    static NecesidadIndividual necesidad(EntidadBeneficiaria entidad, Subcategoria subcategoria, int cantidad) {
        CampaniaNecesidadExtraordinaria campania = new CampaniaNecesidadExtraordinaria(
                entidad, "Campaña de prueba", new ArrayList<>(), "Emergencia", LocalDate.now(), true);
        NecesidadIndividual necesidad = new NecesidadIndividual(subcategoria, cantidad, campania);
        necesidad.setUuid(UUID.randomUUID());
        campania.agregarNecesidad(necesidad);
        return necesidad;
    }

    static Donacion donacion(PersonaHumana donante, BienDonado... bienes) {
        Donacion donacion = new Donacion(
                direccion("Deposito", "1"), donante, "Donacion de prueba",
                new ArrayList<>(List.of(bienes)), LocalDate.now());
        donacion.setUuid(UUID.randomUUID());
        return donacion;
    }

    /** Donación independiente ya persistida (con uuid) y en el estado indicado. */
    static DonacionIndependiente independiente(Donacion donacion, Subcategoria subcategoria,
                                               NecesidadIndividual necesidad, EstadoDeDonacion estadoActual,
                                               BienDonado... bienes) {
        DonacionIndependiente di = new DonacionIndependiente(subcategoria, necesidad, donacion);
        di.setUuid(UUID.randomUUID());
        for (BienDonado bien : bienes) {
            di.agregarBien(bien);
        }
        if (estadoActual != EstadoDeDonacion.EN_DEPOSITO) {
            di.cambiarEstado(new EstadoDonacion(estadoActual, LocalDateTime.now()));
        }
        return di;
    }

    static List<EstadoDeDonacion> historial(DonacionIndependiente di) {
        return di.getHistorialEstados().stream().map(EstadoDonacion::getEstado).toList();
    }
}
