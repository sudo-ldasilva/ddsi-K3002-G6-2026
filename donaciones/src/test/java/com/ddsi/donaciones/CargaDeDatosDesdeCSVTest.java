package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.ddsi.donaciones.service.CargaDeDatosDesdeCSV;
import com.ddsi.donaciones.service.ResultadoCarga;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.Genero;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.PersonaJuridica;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import com.ddsi.donaciones.service.IncentivosService;
import com.ddsi.donaciones.repository.DonanteRepository;

import jakarta.persistence.EntityManager;

/**
 * Tests unitarios de la carga masiva de donantes desde CSV.
 * Se generan CSV chicos en un directorio temporal; el repositorio y el EntityManager están mockeados.
 */
@ExtendWith(MockitoExtension.class)
class CargaDeDatosDesdeCSVTest {

    private static final String ENCABEZADO = "TipoPersona,TipoDoc,Documento,Nombre/Razón Social,Email,Teléfono";

    @TempDir
    Path directorio;

    @Mock private DonanteRepository donanteRepository;
    @Mock private IncentivosService incentivosService;
    @Mock private EntityManager em;

    private CargaDeDatosDesdeCSV carga;

    @BeforeEach
    void setUp() {
        carga = new CargaDeDatosDesdeCSV(donanteRepository, incentivosService);
        ReflectionTestUtils.setField(carga, "em", em); // en la app lo inyecta JPA con @PersistenceContext
    }

    private String csv(String encabezado, String... filas) throws IOException {
        Path archivo = directorio.resolve("donantes-" + System.nanoTime() + ".csv");
        String contenido = "\uFEFF" + encabezado + "\n" + String.join("\n", filas) + "\n"; // con BOM, como el archivo real
        Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
        return archivo.toString();
    }

    private List<Donante> donantesPersistidos(int cantidadEsperada) {
        ArgumentCaptor<Donante> captor = ArgumentCaptor.forClass(Donante.class);
        verify(em, times(cantidadEsperada)).persist(captor.capture());
        return captor.getAllValues();
    }

    // ================================================================ cargarDonantes

    @Test
    void cargarDonantes_conDonantesNuevos_losPersisteYInformaLaCantidad() throws IOException {
        String ruta = csv(ENCABEZADO,
                "HUMANA,DNI,28456905,Ana Navarro,ana@mail.com,+54 11 5181-9600",
                "HUMANA,DNI,11780798,Benjamín Castro,benjamin@mail.com,",
                "JURIDICA,CUIT,30711111111,Fundación Ayuda,contacto@fundacion.org,+54 11 4000-0000");
        when(donanteRepository.findAll()).thenReturn(List.of());

        ResultadoCarga resultado = carga.cargarDonantes(ruta);

        assertEquals(3, resultado.filasLeidas());
        assertEquals(3, resultado.nuevos());
        assertEquals(0, resultado.actualizados());
        assertTrue(resultado.errores().isEmpty());
        assertEquals(List.of("ana@mail.com", "benjamin@mail.com", "contacto@fundacion.org"),
                resultado.donantes().stream().map(ResultadoCarga.DonanteCargado::email).toList());
        assertEquals(List.of("Ana Navarro", "Benjamín Castro", "Fundación Ayuda"),
                resultado.donantes().stream().map(ResultadoCarga.DonanteCargado::nombre).toList());
        List<Donante> persistidos = donantesPersistidos(3);
        PersonaHumana ana = assertInstanceOf(PersonaHumana.class, persistidos.get(0));
        assertEquals("Ana Navarro", ana.getNombreYApellido());
        assertEquals("ana@mail.com", ana.getMail());
        assertEquals("28456905", ana.getDocumento().getNumeroDocumento());
        assertEquals(TipoDocumento.DNI, ana.getDocumento().getTipoDocumento());
        assertTrue(ana.tieneContacto(new Contacto("+54 11 5181-9600", TipoContacto.TELEFONO)));
        assertTrue(ana.isActivo());
        PersonaJuridica fundacion = assertInstanceOf(PersonaJuridica.class, persistidos.get(2));
        assertEquals("Fundación Ayuda", fundacion.getRazonSocial());
    }

    @Test
    void cargarDonantes_aceptaPuntoYComaComoSeparadorYEncabezadoConBom() throws IOException {
        String ruta = csv(ENCABEZADO.replace(",", ";"),
                "HUMANA;DNI;28456905;Ana Navarro;ana@mail.com;1155550000");
        when(donanteRepository.findAll()).thenReturn(List.of());

        ResultadoCarga resultado = carga.cargarDonantes(ruta);

        assertEquals(1, resultado.nuevos());
        assertTrue(resultado.errores().isEmpty());
        donantesPersistidos(1);
    }

    @Test
    void cargarDonantes_avisaElProgresoHastaCompletarElTotal() throws IOException {
        String ruta = csv(ENCABEZADO,
                "HUMANA,DNI,1,Ana,ana@mail.com,",
                "HUMANA,DNI,2,Beto,beto@mail.com,");
        when(donanteRepository.findAll()).thenReturn(List.of());

        List<int[]> avances = new ArrayList<>();
        ResultadoCarga resultado = carga.cargarDonantes(ruta,
                (procesadas, total) -> avances.add(new int[] { procesadas, total }));

        assertEquals(2, resultado.nuevos());
        assertFalse(avances.isEmpty());
        for (int i = 1; i < avances.size(); i++) {
            assertTrue(avances.get(i)[0] >= avances.get(i - 1)[0], "el avance nunca retrocede");
        }
        int[] ultimo = avances.get(avances.size() - 1);
        assertEquals(ultimo[1], ultimo[0], "el último aviso llega al total");
    }

    @Test
    void cargarDonantes_normalizaElMailAMinusculasYSinEspacios() throws IOException {
        String ruta = csv(ENCABEZADO, "HUMANA,DNI,1,Ana,  ANA@Mail.COM ,");
        when(donanteRepository.findAll()).thenReturn(List.of());

        carga.cargarDonantes(ruta);

        assertEquals("ana@mail.com", donantesPersistidos(1).get(0).getMail());
    }

    @Test
    void cargarDonantes_conTipoDeDocumentoDesconocido_loGuardaComoOtro() throws IOException {
        String ruta = csv(ENCABEZADO, "HUMANA,PASAPORTE,AB12345,Ana,ana@mail.com,");
        when(donanteRepository.findAll()).thenReturn(List.of());

        carga.cargarDonantes(ruta);

        assertEquals(TipoDocumento.OTRO, donantesPersistidos(1).get(0).getDocumento().getTipoDocumento());
    }

    @Test
    void cargarDonantes_conUnMailRepetidoEnElArchivo_seQuedaConLaUltimaFila() throws IOException {
        String ruta = csv(ENCABEZADO,
                "HUMANA,DNI,1,Ana Vieja,ana@mail.com,",
                "HUMANA,DNI,2,Beto,beto@mail.com,",
                "HUMANA,DNI,3,Ana Nueva,ana@mail.com,");
        when(donanteRepository.findAll()).thenReturn(List.of());

        ResultadoCarga resultado = carga.cargarDonantes(ruta);

        assertEquals(3, resultado.filasLeidas());
        assertEquals(2, resultado.nuevos());
        assertEquals(1, resultado.repetidosEnArchivo());
        List<String> nombres = donantesPersistidos(2).stream().map(d -> ((PersonaHumana) d).getNombreYApellido()).toList();
        assertTrue(nombres.contains("Ana Nueva"));
        assertFalse(nombres.contains("Ana Vieja"));
    }

    @Test
    void cargarDonantes_conFilasInvalidas_lasReportaConSuNumeroDeLineaYCargaElResto() throws IOException {
        String ruta = csv(ENCABEZADO,
                "HUMANA,DNI,1,Ana,ana@mail.com,",          // línea 2: ok
                "HUMANA,DNI,2,Beto,,",                      // línea 3: falta el mail
                "HUMANA,DNI,,Carla,carla@mail.com,",        // línea 4: falta el documento
                "HUMANA,DNI,4,,dani@mail.com,",             // línea 5: falta el nombre
                "EXTRATERRESTRE,DNI,5,Eli,eli@mail.com,");  // línea 6: tipo de persona desconocido
        when(donanteRepository.findAll()).thenReturn(List.of());

        ResultadoCarga resultado = carga.cargarDonantes(ruta);

        assertEquals(5, resultado.filasLeidas());
        assertEquals(1, resultado.nuevos());
        assertEquals(4, resultado.errores().size());
        assertTrue(resultado.errores().get(0).startsWith("Línea 3:"));
        assertTrue(resultado.errores().get(0).contains("Email"));
        assertTrue(resultado.errores().get(1).startsWith("Línea 4:"));
        assertTrue(resultado.errores().get(2).startsWith("Línea 5:"));
        assertTrue(resultado.errores().get(3).startsWith("Línea 6:"));
        donantesPersistidos(1);
    }

    @Test
    void cargarDonantes_conUnDonanteQueYaExistePorMail_loActualizaEnLugarDeCrearOtro() throws IOException {
        Contacto mail = new Contacto("ana@mail.com", TipoContacto.MAIL);
        PersonaHumana existente = new PersonaHumana("ana@mail.com", new Documento(TipoDocumento.DNI, "1"), "Ana Vieja",
                30, Genero.OTRO, null, mail, new ArrayList<>(List.of(mail)));
        when(donanteRepository.findAll()).thenReturn(List.of(existente));
        String ruta = csv(ENCABEZADO, "HUMANA,CUIL,27111111112,Ana Nueva,ana@mail.com,1155550000");

        ResultadoCarga resultado = carga.cargarDonantes(ruta);

        assertEquals(0, resultado.nuevos());
        assertEquals(1, resultado.actualizados());
        verify(em, never()).persist(any());
        assertEquals("Ana Nueva", existente.getNombreYApellido());
        assertEquals("27111111112", existente.getDocumento().getNumeroDocumento());
        assertEquals(TipoDocumento.CUIL, existente.getDocumento().getTipoDocumento());
        assertTrue(existente.tieneContacto(new Contacto("1155550000", TipoContacto.TELEFONO)), "se agrega el teléfono nuevo");
        assertEquals(30, existente.getEdad(), "los datos que no vienen en el CSV no se tocan");
    }

    // ================================================================ validarDatos

    @Test
    void validarDatos_informaElResultadoPeroNoPersisteNada() throws IOException {
        String ruta = csv(ENCABEZADO,
                "HUMANA,DNI,1,Ana,ana@mail.com,",
                "HUMANA,DNI,2,Beto,beto@mail.com,");
        when(donanteRepository.findAll()).thenReturn(List.of());

        ResultadoCarga resultado = carga.validarDatos(ruta);

        assertEquals(2, resultado.filasLeidas());
        assertEquals(2, resultado.nuevos());
        assertEquals(0, resultado.actualizados());
        verify(em, never()).persist(any());
    }

    @Test
    void validarDatos_conUnDonanteExistente_noLoModifica() throws IOException {
        Contacto mail = new Contacto("ana@mail.com", TipoContacto.MAIL);
        PersonaHumana existente = new PersonaHumana("ana@mail.com", new Documento(TipoDocumento.DNI, "1"), "Ana Vieja",
                30, Genero.OTRO, null, mail, new ArrayList<>(List.of(mail)));
        when(donanteRepository.findAll()).thenReturn(List.of(existente));
        String ruta = csv(ENCABEZADO, "HUMANA,DNI,1,Ana Nueva,ana@mail.com,");

        ResultadoCarga resultado = carga.validarDatos(ruta);

        assertEquals(1, resultado.actualizados());
        assertEquals("Ana Vieja", existente.getNombreYApellido(), "validar no debe modificar los datos");
    }

    // ================================================================ archivos inválidos

    @Test
    void cargarDonantes_conArchivoInexistente_lanzaUnprocessableEntity() {
        String ruta = directorio.resolve("no-existe.csv").toString();

        assertThrows(UnprocessableEntityException.class, () -> carga.cargarDonantes(ruta));
    }

    @Test
    void cargarDonantes_conArchivoVacio_lanzaUnprocessableEntity() throws IOException {
        Path vacio = directorio.resolve("vacio.csv");
        Files.writeString(vacio, "");

        assertThrows(UnprocessableEntityException.class, () -> carga.cargarDonantes(vacio.toString()));
    }
}
