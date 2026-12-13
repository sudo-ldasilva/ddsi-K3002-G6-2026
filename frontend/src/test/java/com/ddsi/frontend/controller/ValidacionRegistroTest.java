package com.ddsi.frontend.controller;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidacionRegistroTest {

    private static Map<String, String> donanteHumanoValido() {
        Map<String, String> f = new HashMap<>();
        f.put("tipo", "Persona humana");
        f.put("tipoDocumento", "DNI");
        f.put("documento", "28.456.921");
        f.put("nombre", "Paula");
        f.put("apellido", "Benítez");
        f.put("edad", "34");
        f.put("genero", "FEMENINO");
        f.put("email", "paula@correo.com");
        f.put("codigoPais", "+54");
        f.put("telefono", "11 4567-8901");
        f.put("calle", "Av. Medrano");
        f.put("altura", "951");
        f.put("pais", "1");
        f.put("provincia", "2");
        f.put("ciudad", "3");
        return f;
    }

    @Test
    void donanteHumanoCompleto_noTieneErrores() {
        assertTrue(ValidacionRegistro.donante(donanteHumanoValido()).isEmpty());
    }

    @Test
    void donanteHumano_marcaCadaCampoConProblemas() {
        Map<String, String> f = donanteHumanoValido();
        f.put("documento", "123");
        f.put("edad", "diez");
        f.put("email", "paula@");
        f.remove("calle");
        f.put("ciudad", "Rosario");

        Map<String, String> errores = ValidacionRegistro.donante(f);

        assertEquals(java.util.Set.of("documento", "edad", "email", "calle", "ciudad"), errores.keySet());
        assertEquals("El DNI tiene que tener 7 u 8 números.", errores.get("documento"));
    }

    @Test
    void donanteHumano_nombreYApellidoNoPuedenSuperarLos40Caracteres() {
        Map<String, String> f = donanteHumanoValido();
        f.put("nombre", "María de los Ángeles Florencia");
        f.put("apellido", "Fernández Echeverría");

        assertTrue(ValidacionRegistro.donante(f).containsKey("apellido"));
    }

    @Test
    void donanteJuridico_exigeCuitDe11NumerosYNoPideDireccion() {
        Map<String, String> f = new HashMap<>();
        f.put("tipo", "Persona jurídica");
        f.put("documento", "30-71234567-8");
        f.put("nombre", "Distribuidora El Molino");
        f.put("tipoJuridica", "EMPRESA");
        f.put("email", "contacto@molino.com");
        f.put("telefono", "1145678901");
        assertTrue(ValidacionRegistro.donante(f).isEmpty());

        f.put("documento", "30-7123");
        assertEquals(java.util.Set.of("documento"), ValidacionRegistro.donante(f).keySet());
    }

    private static Map<String, String> entidadValida() {
        Map<String, String> f = new HashMap<>();
        f.put("razonSocial", "Comedor Los Pibes");
        f.put("tipoEntidad", "Comedor");
        f.put("representante0", "repre@correo.com");
        f.put("codigoPais", "+54");
        f.put("telefono", "11 2560 8707");
        f.put("calle", "Av. Córdoba");
        f.put("altura", "3821");
        f.put("pais", "1");
        f.put("provincia", "2");
        f.put("ciudad", "3");
        return f;
    }

    @Test
    void entidad_conVariosRepresentantesValidos_noTieneErroresYLosOrdenaPorNumero() {
        Map<String, String> f = entidadValida();
        f.put("representante7", "tercera@correo.com");
        f.put("representante2", "segunda@correo.com");

        assertTrue(ValidacionRegistro.entidad(f).isEmpty());
        assertEquals(List.of("repre@correo.com", "segunda@correo.com", "tercera@correo.com"),
                ValidacionRegistro.emailsRepresentantes(f));
    }

    @Test
    void entidad_marcaElRepresentanteVacioInvalidoORepetidoEnSuPropioCampo() {
        Map<String, String> f = entidadValida();
        f.put("representante1", "");
        f.put("representante2", "repre@correo");
        f.put("representante3", "REPRE@correo.com ");

        Map<String, String> errores = ValidacionRegistro.entidad(f);

        assertEquals(ValidacionRegistro.OBLIGATORIO, errores.get("representante1"));
        assertEquals("Ingresá un email válido, como nombre@correo.com.", errores.get("representante2"));
        assertEquals("Este email ya está cargado en otro representante.", errores.get("representante3"));
        assertEquals(java.util.Set.of("representante1", "representante2", "representante3"), errores.keySet());
    }

    @Test
    void entidad_sinRepresentantes_pideAlMenosUno() {
        Map<String, String> f = entidadValida();
        f.remove("representante0");

        assertEquals(java.util.Set.of("representante0"), ValidacionRegistro.entidad(f).keySet());
    }

    @Test
    void entidad_noAdmiteMasRepresentantesQueElMaximo() {
        Map<String, String> f = entidadValida();
        for (int i = 1; i <= ValidacionRegistro.MAX_REPRESENTANTES; i++) f.put("representante" + i, "repre" + i + "@correo.com");

        assertEquals(java.util.Set.of("representante" + ValidacionRegistro.MAX_REPRESENTANTES), ValidacionRegistro.entidad(f).keySet());
    }

    @Test
    void entidad_telefonoConCodigoNoPuedeSuperar15Caracteres() {
        Map<String, String> f = entidadValida();
        f.put("codigoPais", "+598");
        f.put("telefono", "1234567890123");

        assertEquals(java.util.Set.of("telefono"), ValidacionRegistro.entidad(f).keySet());

        f.put("telefono", "11 2560 8707");
        assertTrue(ValidacionRegistro.entidad(f).isEmpty());
    }

    @Test
    void entidad_razonSocialDeMasDe30CaracteresSeMarcaEnSuCampo() {
        Map<String, String> f = new HashMap<>();
        f.put("razonSocial", "Asociación Civil Comedor Comunitario Los Pibes");

        Map<String, String> errores = ValidacionRegistro.entidad(f);

        assertEquals("Puede tener como máximo 30 caracteres.", errores.get("razonSocial"));
        assertEquals(ValidacionRegistro.OBLIGATORIO, errores.get("tipoEntidad"));
    }

    @Test
    void chofer_sinCamionNiEmailValido() {
        Map<String, String> f = new HashMap<>();
        f.put("nombre", "Martín Gómez");
        f.put("email", "martin.correo.com");

        assertEquals(java.util.Set.of("email", "patente"), ValidacionRegistro.chofer(f).keySet());
    }

    @Test
    void documentoNormalizado_quitaSeparadoresSalvoEnOtro() {
        assertEquals("28456921", ValidacionRegistro.documentoNormalizado("DNI", "28.456.921"));
        assertEquals("30712345678", ValidacionRegistro.documentoNormalizado("CUIT", "30-71234567-8"));
        assertEquals("AB-123", ValidacionRegistro.documentoNormalizado("OTRO", " AB-123 "));
    }
}
