package com.ddsi.incentivos.integracion;

import static com.ddsi.incentivos.integracion.IncentivosFixtures.categoria;
import static com.ddsi.incentivos.integracion.IncentivosFixtures.donante;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Ranking;
import com.ddsi.incentivos.dto.ContactoRequestDTO;
import com.ddsi.incentivos.dto.DonanteRequestDTO;
import com.ddsi.incentivos.dto.DonanteResponseDTO;
import com.ddsi.incentivos.dto.RankingResponseDTO;
import com.ddsi.incentivos.errors.CategoriaNotFoundException;
import com.ddsi.incentivos.errors.ContactoNotFoundException;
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
 * CASOS DE USO: "Ranking mensual de donantes" y "Alta / baja / contactos de un donante en Incentivos".
 *
 * El ranking es del último mes cerrado: se calcula una vez y se guarda; las siguientes consultas leen el guardado.
 * Integran (REALES): GestorIncentivos + dominio. Mocks: repositorios y servicios externos.
 */
class RankingYDonantesIntegrationTest {

    private DonanteRepository donanteRepository;
    private RankingRepository rankingRepository;
    private CategoriaRepository categoriaRepository;
    private ContactoRepository contactoRepository;
    private GestorIncentivos gestor;

    @BeforeEach
    void setUp() {
        donanteRepository = mock(DonanteRepository.class);
        rankingRepository = mock(RankingRepository.class);
        categoriaRepository = mock(CategoriaRepository.class);
        contactoRepository = mock(ContactoRepository.class);
        gestor = new GestorIncentivos(donanteRepository, categoriaRepository, mock(MisionRepository.class),
                rankingRepository, mock(DonacionRepository.class), contactoRepository,
                mock(NotificacionDispatcherService.class), mock(N8nService.class));
        when(donanteRepository.save(any(Donante.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    // ================================================================== ranking

    @Test
    @DisplayName("Ranking: es del mes anterior; si no hay uno guardado se calcula, se guarda con anio y mes correctos y se devuelve en orden")
    void rankingNuevo() {
        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        Donante primero = donante(categoria(1, "Oro", null), 0);
        Donante segundo = donante(categoria(1, "Oro", null), 0);
        when(donanteRepository.obtenerRankingDonantesMes(mesAnterior.atDay(1), mesAnterior.plusMonths(1).atDay(1)))
                .thenReturn(List.of(primero, segundo));

        RankingResponseDTO ranking = gestor.rankingMensual();

        assertEquals(List.of(primero.getUuid(), segundo.getUuid()), ranking.posiciones().stream().map(RankingResponseDTO.Posicion::uuid).toList());
        ArgumentCaptor<Ranking> guardado = ArgumentCaptor.forClass(Ranking.class);
        verify(rankingRepository).save(guardado.capture());
        assertEquals(mesAnterior.getYear(), guardado.getValue().getAnio());
        assertEquals(mesAnterior.getMonthValue(), guardado.getValue().getMes());
    }

    @Test
    @DisplayName("Ranking: si ya hay uno guardado para el mes anterior se usa y no se recalcula")
    void rankingGuardadoSeReutiliza() {
        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        Donante donante = donante(categoria(1, "Oro", null), 0);
        Ranking guardado = new Ranking(mesAnterior.getYear(), mesAnterior.getMonthValue(), new ArrayList<>(List.of(donante)));
        when(rankingRepository.findByAnioAndMes(mesAnterior.getYear(), mesAnterior.getMonthValue())).thenReturn(Optional.of(guardado));

        RankingResponseDTO ranking = gestor.rankingMensual();

        assertEquals(1, ranking.posiciones().size());
        verify(donanteRepository, never()).obtenerRankingDonantesMes(any(), any());
        verify(rankingRepository, never()).save(any(Ranking.class));
    }

    // ================================================================== donantes

    @Test
    @DisplayName("Crear donante: arranca activo en la categoría inicial (id 1), sin insignias ni progreso")
    void crearDonante() {
        Categoria inicial = categoria(1, "Bronce", null);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(inicial));
        UUID uuid = UUID.randomUUID();

        DonanteResponseDTO creado = gestor.crearDonante(new DonanteRequestDTO(uuid, "Javier"));

        assertEquals(uuid, creado.getUuid());
        assertEquals("Bronce", creado.getCategoriaActual().getNombre());
        assertEquals(0, creado.getIndiceMisionActual());
        assertTrue(creado.getInsignias().isEmpty());
        assertTrue(creado.getMostrarInsignias());
    }

    @Test
    @DisplayName("Crear donante: si no existe la categoría inicial -> CategoriaNotFoundException y no se guarda")
    void crearDonanteSinCategoriaInicial() {
        assertThrows(CategoriaNotFoundException.class,
                () -> gestor.crearDonante(new DonanteRequestDTO(UUID.randomUUID(), "Alberto")));

        verify(donanteRepository, never()).save(any(Donante.class));
    }

    @Test
    @DisplayName("Eliminar donante: baja lógica (queda inactivo y se guarda)")
    void eliminarDonante() {
        Donante ana = donante(categoria(1, "Bronce", null), 0);
        when(donanteRepository.findById(ana.getUuid())).thenReturn(Optional.of(ana));

        gestor.eliminarDonante(ana.getUuid());

        assertFalse(ana.isActivo());
        verify(donanteRepository).save(ana);
    }

    @Test
    @DisplayName("Eliminar / consultar / cambiar preferencia de un donante inexistente -> DonanteNotFoundException")
    void donanteInexistente() {
        UUID uuid = UUID.randomUUID();

        assertThrows(DonanteNotFoundException.class, () -> gestor.eliminarDonante(uuid));
        assertThrows(DonanteNotFoundException.class, () -> gestor.getDonante(uuid));
        assertThrows(DonanteNotFoundException.class, () -> gestor.cambiarMostrarInsignia(uuid, false));
        assertThrows(DonanteNotFoundException.class, () -> gestor.getInsigniasDonante(uuid));
        verify(donanteRepository, never()).save(any(Donante.class));
    }

    @Test
    @DisplayName("Cambiar preferencia de mostrar insignias")
    void cambiarMostrarInsignias() {
        Donante ana = donante(categoria(1, "Bronce", null), 0);
        when(donanteRepository.findById(ana.getUuid())).thenReturn(Optional.of(ana));

        gestor.cambiarMostrarInsignia(ana.getUuid(), false);

        assertFalse(ana.mostrarInsignias());
        verify(donanteRepository).save(ana);
    }

    @Test
    @DisplayName("Agregar contacto: se suma a los del donante y se guarda")
    void agregarContacto() {
        Donante ana = donante(categoria(1, "Bronce", null), 0);
        when(donanteRepository.findById(ana.getUuid())).thenReturn(Optional.of(ana));

        Contacto agregado = gestor.agregarContacto(ana.getUuid(), new ContactoRequestDTO(2L, "1155550000", "WHATSAPP"));

        assertEquals(2, ana.getContactos().size());
        assertEquals("1155550000", agregado.getDireccion());
        verify(donanteRepository).save(ana);
    }

    @Test
    @DisplayName("Agregar contacto a un donante inexistente -> DonanteNotFoundException")
    void agregarContactoDonanteInexistente() {
        assertThrows(DonanteNotFoundException.class,
                () -> gestor.agregarContacto(UUID.randomUUID(), new ContactoRequestDTO(2L, "1155550000", "SMS")));
    }

    @Test
    @DisplayName("Eliminar contacto inexistente -> ContactoNotFoundException y no se borra nada")
    void eliminarContactoInexistente() {
        assertThrows(ContactoNotFoundException.class, () -> gestor.eliminarContacto(404L));

        verify(contactoRepository, never()).deleteById(any(Long.class));
    }
}