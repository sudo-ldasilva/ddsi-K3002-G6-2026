package com.ddsi.incentivos.integracion;

import static com.ddsi.incentivos.integracion.IncentivosFixtures.categoria;
import static com.ddsi.incentivos.integracion.IncentivosFixtures.donacionDTO;
import static com.ddsi.incentivos.integracion.IncentivosFixtures.donacionEntidad;
import static com.ddsi.incentivos.integracion.IncentivosFixtures.donante;
import static com.ddsi.incentivos.integracion.IncentivosFixtures.paquete;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClientException;

import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.MisionCompletitud;
import com.ddsi.incentivos.domain.Incentivos.MisionDonacionExitosa;
import com.ddsi.incentivos.errors.DonacionIndependienteYaEntregadaException;
import com.ddsi.incentivos.errors.DonacionNotFoundException;
import com.ddsi.incentivos.errors.DonanteNotFoundException;
import com.ddsi.incentivos.repository.CategoriaRepository;
import com.ddsi.incentivos.repository.ContactoRepository;
import com.ddsi.incentivos.repository.DonacionRepository;
import com.ddsi.incentivos.repository.DonanteRepository;
import com.ddsi.incentivos.repository.MisionRepository;
import com.ddsi.incentivos.repository.RankingRepository;
import com.ddsi.incentivos.services.GestorIncentivos;
import com.ddsi.incentivos.services.N8nService;
import com.ddsi.incentivos.services.NotificacionDispatcherService;

/**
 * CASO DE USO: "Donaciones informa donaciones nuevas / entregadas y el donante progresa (misiones, insignias, categorías)"
 *
 * actualizarProgreso(): llega la lista de donaciones independientes de un donante, se evalúa la misión actual,
 * si se cumple se otorga insignia, se avanza a la siguiente misión (en cascada con la misma donación) y, si se
 * terminaron las de la categoría, se asciende. Cada logro se notifica por el servicio de Notificaciones y por n8n.
 * marcarEntregada(): la entidad recibió la donación; cuenta para las misiones de "donación exitosa".
 *
 * Integran (REALES): GestorIncentivos + Donante + Categoria + Mision* + Insignia.
 * Mocks: repositorios, NotificacionDispatcherService y N8nService.
 */
/*
class ProgresoDeDonanteIntegrationTest {

    private DonanteRepository donanteRepository;
    private DonacionRepository donacionRepository;
    private NotificacionDispatcherService dispatcher;
    private N8nService n8n;
    private GestorIncentivos gestor;
    private final Map<UUID, Donante> bd = new HashMap<>();

    @BeforeEach
    void setUp() {
        donanteRepository = mock(DonanteRepository.class);
        donacionRepository = mock(DonacionRepository.class);
        dispatcher = mock(NotificacionDispatcherService.class);
        n8n = mock(N8nService.class);
        gestor = new GestorIncentivos(donanteRepository, mock(CategoriaRepository.class), mock(MisionRepository.class),
                mock(RankingRepository.class), donacionRepository, mock(ContactoRepository.class),
                dispatcher, n8n);

        when(donanteRepository.findById(any(UUID.class)))
                .thenAnswer(inv -> Optional.ofNullable(bd.get(inv.<UUID>getArgument(0))));
        when(donanteRepository.save(any(Donante.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Donante persistido(Donante donante) {
        bd.put(donante.getUUID(), donante);
        return donante;
    }

    // ================================================================== actualizarProgreso

    @Test
    @DisplayName("Una donación que no alcanza para la misión suma progreso, no da insignia y no notifica")
    void progresoParcial() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionCompletitud("Variedad", 2, "categorias")), 0));

        gestor.actualizarProgreso(paquete(ana, donacionDTO(ana.getUUID(), 1L)));

        assertEquals(1, ana.getProgresoActual());
        assertTrue(ana.getInsignias().isEmpty());
        assertEquals(0, ana.getIndiceMisionActual());
        verifyNoInteractions(dispatcher, n8n);
        verify(donanteRepository).save(ana);
    }

    @Test
    @DisplayName("Completar la misión da insignia, avanza a la siguiente misión y notifica por Notificaciones y por n8n")
    void completaMision() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionCompletitud("Variedad", 2, "categorias")), 0));

        gestor.actualizarProgreso(paquete(ana, donacionDTO(ana.getUUID(), 1L), donacionDTO(ana.getUUID(), 2L)));

        assertEquals(1, ana.getInsignias().size());
        assertEquals("Variedad", ana.getInsignias().get(0).getMision().getNombre());
        assertEquals(1, ana.getIndiceMisionActual());
        assertEquals(0, ana.getProgresoActual());
        verify(dispatcher).notificar(eq(ana.getContactos()), eq("Has conseguido la insignia Variedad"));
        verify(n8n).notificar("ana@mail.com", "Bronce", "Ha conseguido la insignia Variedad");
        verify(donanteRepository).save(ana);
    }

    @Test
    @DisplayName("Donar dos veces la misma categoría de bien no suma en una misión de variedad")
    void mismaCategoriaNoSuma() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionCompletitud("Variedad", 2, "categorias")), 0));

        gestor.actualizarProgreso(paquete(ana, donacionDTO(ana.getUUID(), 1L), donacionDTO(ana.getUUID(), 1L)));

        assertEquals(1, ana.getProgresoActual());
        assertTrue(ana.getInsignias().isEmpty());
    }

    @Test
    @DisplayName("Reenviar la misma donación no cambia el progreso (idempotencia)")
    void reenvioNoDuplicaProgreso() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionCompletitud("Variedad", 3, "categorias")), 0));
        var paquete = paquete(ana, donacionDTO(ana.getUUID(), 1L));

        gestor.actualizarProgreso(paquete);
        gestor.actualizarProgreso(paquete);

        assertEquals(1, ana.getProgresoActual());
    }

    @Test
    @DisplayName("Una misma donación puede completar varias misiones seguidas (cascada) y se notifica cada insignia")
    void cascadaDeMisiones() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null,
                new MisionCompletitud("Primera", 1, "categorias"),
                new MisionCompletitud("Segunda", 1, "categorias"),
                new MisionCompletitud("Tercera", 2, "categorias")), 0));

        gestor.actualizarProgreso(paquete(ana, donacionDTO(ana.getUUID(), 1L)));

        assertEquals(2, ana.getInsignias().size());
        assertEquals(2, ana.getIndiceMisionActual());
        assertEquals(1, ana.getProgresoActual());
        verify(dispatcher, times(2)).notificar(any(), anyString());
    }

    @Test
    @DisplayName("Al completar la última misión de la categoría se asciende a la siguiente y se notifica la promoción")
    void ascensoDeCategoria() {
        Categoria plata = categoria(2, "Plata", null, new MisionCompletitud("Muchas", 5, "categorias"));
        Donante ana = persistido(donante(
                categoria(1, "Bronce", plata, new MisionCompletitud("Variedad", 1, "categorias")), 0));

        gestor.actualizarProgreso(paquete(ana, donacionDTO(ana.getUUID(), 1L)));

        assertEquals("Plata", ana.getCategoriaActual().getNombre());
        assertEquals(0, ana.getIndiceMisionActual());
        verify(dispatcher).notificar(eq(ana.getContactos()), eq("Has sido promovido a la categoría Plata"));
    }

    @Test
    @DisplayName("Donante en la última categoría y con todas las misiones hechas: la donación se guarda y no pasa nada más")
    void sinMasMisiones() {
        Donante ana = persistido(donante(categoria(1, "Oro", null, new MisionCompletitud("Variedad", 1, "categorias")), 1));

        assertDoesNotThrow(() -> gestor.actualizarProgreso(paquete(ana, donacionDTO(ana.getUUID(), 1L))));

        verifyNoInteractions(dispatcher, n8n);
        verify(donanteRepository).save(ana);
    }

    @Test
    @DisplayName("Paquete sin donaciones: se guarda el donante sin cambios")
    void paqueteVacio() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionCompletitud("Variedad", 2, "categorias")), 0));

        gestor.actualizarProgreso(paquete(ana));

        assertEquals(0, ana.getProgresoActual());
        verifyNoInteractions(dispatcher, n8n);
    }

    @Test
    @DisplayName("Donante inexistente -> DonanteNotFoundException y no se guarda nada")
    void donanteInexistente() {
        Donante fantasma = donante(categoria(1, "Bronce", null), 0);   // nunca se persiste

        assertThrows(DonanteNotFoundException.class,
                () -> gestor.actualizarProgreso(paquete(fantasma, donacionDTO(fantasma.getUUID(), 1L))));

        verify(donanteRepository, never()).save(any(Donante.class));
    }

    @Test
    @DisplayName("Una donación del paquete que apunta a otro donante inexistente -> DonanteNotFoundException y no se guarda")
    void donacionDeDonanteInexistente() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionCompletitud("Variedad", 2, "categorias")), 0));

        assertThrows(DonanteNotFoundException.class,
                () -> gestor.actualizarProgreso(paquete(ana, donacionDTO(UUID.randomUUID(), 1L))));

        verify(donanteRepository, never()).save(any(Donante.class));
    }

 */

    /**
     * [POSIBLE BUG] progresarEnMision hace donante.getContactos().getFirst() para avisar a n8n. Si el donante no
     * tiene ningún contacto (por ejemplo se los borraron todos con DELETE /contactos) y completa una misión,
     * getFirst() lanza NoSuchElementException y la actualización entera falla (Donaciones lo ve como "Incentivos caído").
     */
    /*
    @Test
    @DisplayName("[POSIBLE BUG] Donante sin contactos que completa una misión no debería romper (NoSuchElementException)")
    void donanteSinContactos() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionCompletitud("Primera", 1, "categorias")), 0));
        ana.getContactos().clear();

        assertDoesNotThrow(() -> gestor.actualizarProgreso(paquete(ana, donacionDTO(ana.getUUID(), 1L))));
    }

     */

    /**
     * [POSIBLE BUG] Las notificaciones (servicio de Notificaciones, n8n) son accesorias, pero se hacen ANTES de
     * donanteRepository.save(donante) y GestorIncentivos no tiene @Transactional. Si el servicio de Notificaciones
     * está caído la excepción corta el método: el progreso y la insignia no se guardan, y Donaciones recibe un error.
     * Se espera que el progreso se guarde igual.
     */
    /*
    @Test
    @DisplayName("[POSIBLE BUG] Si el servicio de Notificaciones está caído, el progreso del donante igual se debería guardar")
    void notificacionesCaidoNoPierdeProgreso() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionCompletitud("Primera", 1, "categorias")), 0));
        doThrow(new RestClientException("notificaciones caído")).when(dispatcher).notificar(any(), anyString());

        try {
            gestor.actualizarProgreso(paquete(ana, donacionDTO(ana.getUUID(), 1L)));
        } catch (RuntimeException tolerada) {
            // propagar el error al final sería aceptable; perder el progreso no
        }

        verify(donanteRepository).save(ana);
    }
     */

    /*
    @Test
    @DisplayName("[POSIBLE BUG] Si n8n está caído, el progreso del donante igual se debería guardar")
    void n8nCaidoNoPierdeProgreso() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionCompletitud("Primera", 1, "categorias")), 0));
        doThrow(new RestClientException("n8n caído")).when(n8n).notificar(anyString(), anyString(), anyString());

        try {
            gestor.actualizarProgreso(paquete(ana, donacionDTO(ana.getUUID(), 1L)));
        } catch (RuntimeException tolerada) {
            // idem
        }

        verify(donanteRepository).save(ana);
    }

    // ================================================================== misión "donación exitosa" / marcarEntregada

    @Test
    @DisplayName("Donaciones recién informadas (no entregadas) no suman a una misión de donación exitosa")
    void sinEntregarNoSuma() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionDonacionExitosa("Entregas", 2, "entregas")), 0));

        gestor.actualizarProgreso(paquete(ana, donacionDTO(ana.getUUID(), 1L)));

        assertEquals(0, ana.getProgresoActual());
    }

    @Test
    @DisplayName("marcarEntregada suma de a una y al llegar a la cantidad necesaria da la insignia")
    void marcarEntregadaSumaYCompleta() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionDonacionExitosa("Entregas", 2, "entregas")), 0));
        DonacionIndependiente primera = donacionEntidad(ana, 1L);
        DonacionIndependiente segunda = donacionEntidad(ana, 2L);
        when(donacionRepository.findById(primera.getUuid())).thenReturn(Optional.of(primera));
        when(donacionRepository.findById(segunda.getUuid())).thenReturn(Optional.of(segunda));

        gestor.marcarEntregada(primera.getUuid());
        assertTrue(primera.getEntregada());
        assertEquals(1, ana.getProgresoActual());
        assertTrue(ana.getInsignias().isEmpty());

        gestor.marcarEntregada(segunda.getUuid());
        assertEquals(1, ana.getInsignias().size());
        verify(dispatcher).notificar(eq(ana.getContactos()), eq("Has conseguido la insignia Entregas"));
        verify(donacionRepository).save(primera);
        verify(donacionRepository).save(segunda);
    }

    @Test
    @DisplayName("marcarEntregada: donación inexistente -> DonacionNotFoundException")
    void marcarEntregadaInexistente() {
        assertThrows(DonacionNotFoundException.class, () -> gestor.marcarEntregada(UUID.randomUUID()));

        verify(donanteRepository, never()).save(any(Donante.class));
    }

    @Test
    @DisplayName("marcarEntregada: si ya estaba entregada -> DonacionIndependienteYaEntregadaException y no suma de nuevo")
    void marcarEntregadaDosVeces() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionDonacionExitosa("Entregas", 5, "entregas")), 0));
        DonacionIndependiente donacion = donacionEntidad(ana, 1L);
        donacion.setEntregada(true);
        when(donacionRepository.findById(donacion.getUuid())).thenReturn(Optional.of(donacion));

        assertThrows(DonacionIndependienteYaEntregadaException.class, () -> gestor.marcarEntregada(donacion.getUuid()));

        assertEquals(0, ana.getProgresoActual());
        verify(donacionRepository, never()).save(any(DonacionIndependiente.class));
    }
*/
    /**
     * [POSIBLE BUG] marcarEntregada guarda la donación como entregada=true y DESPUÉS evalúa misiones y notifica.
     * Sin @Transactional, si la notificación falla la donación queda entregada en la base pero el donante no se
     * guarda; el reintento de Donaciones recibe "ya entregada" y el progreso se pierde para siempre.
     */
    /*
    @Test
    @DisplayName("[POSIBLE BUG] marcarEntregada: si falla la notificación, el progreso del donante igual se debería guardar")
    void marcarEntregadaConNotificacionesCaido() {
        Donante ana = persistido(donante(categoria(1, "Bronce", null, new MisionDonacionExitosa("Entregas", 1, "entregas")), 0));
        DonacionIndependiente donacion = donacionEntidad(ana, 1L);
        when(donacionRepository.findById(donacion.getUuid())).thenReturn(Optional.of(donacion));
        doThrow(new RestClientException("notificaciones caído")).when(dispatcher).notificar(any(), anyString());

        try {
            gestor.marcarEntregada(donacion.getUuid());
        } catch (RuntimeException tolerada) {
            // idem
        }

        verify(donanteRepository).save(ana);
    }
}


     */