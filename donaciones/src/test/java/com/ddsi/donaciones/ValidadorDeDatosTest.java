package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.util.ArrayList;
import java.util.List;

import com.ddsi.donaciones.service.CriterioDuplicado;
import com.ddsi.donaciones.service.CriterioMail;
import com.ddsi.donaciones.service.ValidadorDeDatos;
import org.junit.jupiter.api.Test;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.Genero;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;

/** Tests unitarios de la detección de donantes duplicados (CriterioMail y ValidadorDeDatos). */
class ValidadorDeDatosTest {

    private Donante donante(String mail, String dni, Contacto... otrosContactos) {
        Contacto cMail = new Contacto(mail, TipoContacto.MAIL);
        List<Contacto> contactos = new ArrayList<>(List.of(cMail));
        contactos.addAll(List.of(otrosContactos));
        return new PersonaHumana(mail, new Documento(TipoDocumento.DNI, dni), "Nombre", 30, Genero.OTRO, null, cMail, contactos);
    }

    // ---------------------------------------------------------------- CriterioMail

    @Test
    void criterioMail_conElMismoMail_esPosibleDuplicado() {
        assertTrue(new CriterioMail().sonPosibleDuplicado(donante("ana@mail.com", "1"), donante("ana@mail.com", "2")));
    }

    @Test
    void criterioMail_ignoraMayusculasYEspacios() {
        assertTrue(new CriterioMail().sonPosibleDuplicado(donante("ana@mail.com", "1"), donante("  ANA@Mail.COM ", "2")));
    }

    @Test
    void criterioMail_conMailsDistintos_noEsDuplicado() {
        assertFalse(new CriterioMail().sonPosibleDuplicado(donante("ana@mail.com", "1"), donante("beto@mail.com", "2")));
    }

    @Test
    void criterioMail_soloComparaContactosDeTipoMail() {
        // el teléfono es igual en ambos pero eso no cuenta como mail repetido
        Contacto tel1 = new Contacto("1155550000", TipoContacto.TELEFONO);
        Contacto tel2 = new Contacto("1155550000", TipoContacto.TELEFONO);

        assertFalse(new CriterioMail().sonPosibleDuplicado(donante("ana@mail.com", "1", tel1), donante("beto@mail.com", "2", tel2)));
    }

    // ---------------------------------------------------------------- ValidadorDeDatos

    @Test
    void validador_conCriteriosPredeterminados_detectaUnDonanteYaExistentePorMail() {
        ValidadorDeDatos validador = ValidadorDeDatos.conCriteriosPredeterminados();
        List<Donante> actuales = List.of(donante("ana@mail.com", "1"), donante("beto@mail.com", "2"));

        assertTrue(validador.existeElDonante(actuales, donante("beto@mail.com", "9")));
        assertFalse(validador.existeElDonante(actuales, donante("carla@mail.com", "3")));
    }

    @Test
    void validador_sinDonantesActuales_nuncaEncuentraDuplicados() {
        assertFalse(ValidadorDeDatos.conCriteriosPredeterminados().existeElDonante(List.of(), donante("ana@mail.com", "1")));
    }

    @Test
    void validador_consultaATodosLosCriteriosQueTenga() {
        CriterioDuplicado noDuplica = mock(CriterioDuplicado.class);
        CriterioDuplicado duplica = mock(CriterioDuplicado.class);
        Donante existente = donante("ana@mail.com", "1");
        Donante candidato = donante("otra@mail.com", "2");
        when(noDuplica.sonPosibleDuplicado(any(), any())).thenReturn(false);
        when(duplica.sonPosibleDuplicado(existente, candidato)).thenReturn(true);

        boolean existe = new ValidadorDeDatos(List.of(noDuplica, duplica)).existeElDonante(List.of(existente), candidato);

        assertTrue(existe, "alcanza con que UN criterio diga que es duplicado");
        verify(noDuplica).sonPosibleDuplicado(existente, candidato);
    }
}
