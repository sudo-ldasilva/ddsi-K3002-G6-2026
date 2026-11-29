package com.ddsi.incentivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.domain.Incentivos.MisionHabilDonador;
import com.ddsi.incentivos.errors.ContactoNotFoundException;
import com.ddsi.incentivos.errors.MisionNotFoundException;

/**
 * Tests unitarios de Donante y Categoria (progresión de misiones y categorías).
 * No necesitan mocks: son objetos de dominio que no tienen colaboradores externos.
 */
class DonanteTest {

    private Mision mision1;
    private Mision mision2;
    private Categoria plata;
    private Categoria bronce;

    @BeforeEach
    void setUp() {
        mision1 = new MisionHabilDonador("Primera", 3, "bienes");
        mision2 = new MisionHabilDonador("Segunda", 5, "bienes");
        plata = new Categoria("Plata", new ArrayList<>(List.of(mision1)), null);
        bronce = new Categoria("Bronce", new ArrayList<>(List.of(mision1, mision2)), plata);
    }

    private Donante nuevoDonante(Categoria categoria) {
        return new Donante(UUID.randomUUID(), "Luciano", categoria, 0, new ArrayList<>(), true);
    }

    // ---------------------------------------------------------------- construcción

    @Test
    void constructor_sinUuid_lanzaExcepcion() {
        assertThrows(RuntimeException.class, () -> new Donante(null, "Diego", bronce, 0, new ArrayList<>(), true));
    }

    @Test
    void constructor_dejaAlDonanteActivoYSinDonacionesNiContactos() {
        Donante donante = nuevoDonante(bronce);

        assertTrue(donante.isActivo());
        assertTrue(donante.getDonaciones().isEmpty());
        assertTrue(donante.getContactos().isEmpty());
    }

    // ---------------------------------------------------------------- misión actual

    @Test
    void tieneMisionActual_conIndiceDentroDeLasMisiones_esTrueYDevuelveEsaMision() {
        Donante donante = nuevoDonante(bronce);

        assertTrue(donante.tieneMisionActual());
        assertSame(mision1, donante.getMisionActual());
    }

    @Test
    void tieneMisionActual_cuandoYaCompletoTodasLasMisiones_esFalse() {
        Donante donante = nuevoDonante(bronce);
        donante.siguienteMision();
        donante.siguienteMision();

        assertFalse(donante.tieneMisionActual());
    }

    @Test
    void tieneMisionActual_sinCategoria_esFalse() {
        Donante donante = nuevoDonante(null);

        assertFalse(donante.tieneMisionActual());
    }

    @Test
    void getMisionActual_sinMisionesPendientes_lanzaMisionNotFound() {
        Donante donante = nuevoDonante(bronce);
        donante.siguienteMision();
        donante.siguienteMision();

        assertThrows(MisionNotFoundException.class, donante::getMisionActual);
    }

    @Test
    void siguienteMision_avanzaElIndiceYReseteaElProgreso() {
        Donante donante = nuevoDonante(bronce);
        donante.setProgresoActual(4);

        donante.siguienteMision();

        assertEquals(1, donante.getIndiceMisionActual());
        assertEquals(0, donante.getProgresoActual());
        assertSame(mision2, donante.getMisionActual());
    }

    // ---------------------------------------------------------------- cambio de categoría

    @Test
    void cambiarCategoria_conMisionesPendientes_noCambiaDeCategoria() {
        Donante donante = nuevoDonante(bronce);
        donante.siguienteMision(); // completó 1 de 2

        assertFalse(donante.cambiarCategoria());
        assertSame(bronce, donante.getCategoriaActual());
    }

    @Test
    void cambiarCategoria_conTodasLasMisionesCompletas_pasaALaSiguienteYReseteaMisionYProgreso() {
        Donante donante = nuevoDonante(bronce);
        donante.siguienteMision();
        donante.siguienteMision();
        donante.setProgresoActual(2);

        assertTrue(donante.cambiarCategoria());

        assertSame(plata, donante.getCategoriaActual());
        assertEquals(0, donante.getIndiceMisionActual());
        assertEquals(0, donante.getProgresoActual());
    }

    @Test
    void cambiarCategoria_enLaUltimaCategoria_noPuedePromoverse() {
        Donante donante = nuevoDonante(plata); // plata no tiene categoría siguiente
        donante.siguienteMision();

        assertFalse(donante.cambiarCategoria());
        assertSame(plata, donante.getCategoriaActual());
    }

    @Test
    void cambiarCategoria_sinCategoria_devuelveFalse() {
        assertFalse(nuevoDonante(null).cambiarCategoria());
    }

    // ---------------------------------------------------------------- insignias y donaciones

    @Test
    void agregarInsignia_laIncorporaALasInsigniasDelDonante() {
        Donante donante = nuevoDonante(bronce);
        Insignia insignia = new Insignia(LocalDate.now(), mision1);

        donante.agregarInsignia(insignia);

        assertEquals(1, donante.getInsignias().size());
        assertSame(insignia, donante.getInsignias().get(0));
    }

    // ---------------------------------------------------------------- contactos

    @Test
    void agregarContacto_yEliminarContacto_modificanLosContactosDelDonante() {
        Donante donante = nuevoDonante(bronce);
        donante.agregarContacto(new Contacto(1L, "a@mail.com", "MAIL"));
        donante.agregarContacto(new Contacto(2L, "1155550000", "SMS"));
        assertEquals(2, donante.getContactos().size());

        donante.eliminarContacto(1L);

        assertEquals(1, donante.getContactos().size());
        assertEquals(2L, donante.getContactos().get(0).getId());
    }

    @Test
    void eliminarContacto_inexistente_lanzaContactoNotFound() {
        Donante donante = nuevoDonante(bronce);
        donante.agregarContacto(new Contacto(1L, "a@mail.com", "MAIL"));

        assertThrows(ContactoNotFoundException.class, () -> donante.eliminarContacto(99L));
        assertEquals(1, donante.getContactos().size());
    }
}
