package com.ddsi.incentivos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ddsi.incentivos.services.GestorIncentivos;
import com.ddsi.incentivos.services.N8nService;
import com.ddsi.incentivos.services.NotificacionDispatcherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ddsi.incentivos.domain.Donante.Contacto;
import com.ddsi.incentivos.domain.Donante.DonacionIndependiente;
import com.ddsi.incentivos.domain.Donante.Donante;
import com.ddsi.incentivos.domain.Incentivos.Categoria;
import com.ddsi.incentivos.domain.Incentivos.Insignia;
import com.ddsi.incentivos.domain.Incentivos.Mision;
import com.ddsi.incentivos.domain.Incentivos.MisionDonacionExitosa;
import com.ddsi.incentivos.domain.Incentivos.MisionHabilDonador;
import com.ddsi.incentivos.domain.Incentivos.Ranking;
import com.ddsi.incentivos.dto.ContactoRequestDTO;
import com.ddsi.incentivos.dto.DonacionIndependienteDTO;
import com.ddsi.incentivos.dto.DonacionesPorUUIDDTO;
import com.ddsi.incentivos.dto.DonanteRequestDTO;
import com.ddsi.incentivos.dto.DonanteResponseDTO;
import com.ddsi.incentivos.dto.RankingResponseDTO;
import com.ddsi.incentivos.errors.CategoriaNotFoundException;
import com.ddsi.incentivos.errors.ContactoNotFoundException;
import com.ddsi.incentivos.errors.DonacionIndependienteYaEntregadaException;
import com.ddsi.incentivos.errors.DonacionNotFoundException;
import com.ddsi.incentivos.errors.DonanteNotFoundException;
import com.ddsi.incentivos.errors.MesDeRankingInvalidoException;
import com.ddsi.incentivos.repository.CategoriaRepository;
import com.ddsi.incentivos.repository.ContactoRepository;
import com.ddsi.incentivos.repository.DonacionRepository;
import com.ddsi.incentivos.repository.DonanteRepository;
import com.ddsi.incentivos.repository.InsigniaRepository;
import com.ddsi.incentivos.repository.MisionRepository;
import com.ddsi.incentivos.repository.RankingRepository;

/**
 * Tests unitarios de GestorIncentivos.
 * Todos los colaboradores (repositorios, servicio de notificaciones y n8n) están mockeados con Mockito,
 * así que no hace falta base de datos ni servicios externos.
 */
@ExtendWith(MockitoExtension.class)
class GestorIncentivosTest {

    @Mock private DonanteRepository donanteRepository;
    @Mock private CategoriaRepository categoriaRepository;
    @Mock private MisionRepository misionRepository;
    @Mock private RankingRepository rankingRepository;
    @Mock private DonacionRepository donacionRepository;
    @Mock private ContactoRepository contactoRepository;
    @Mock private InsigniaRepository insigniaRepository;
    @Mock private NotificacionDispatcherService notificacionDispatcherService;
    @Mock private N8nService n8nService;

    private GestorIncentivos gestor;

    private String nombreDonante;
    private UUID uuidDonante;
    private Contacto contacto;

    @BeforeEach
    void setUp() {
        gestor = new GestorIncentivos(donanteRepository, categoriaRepository, misionRepository, rankingRepository,
                donacionRepository, contactoRepository, notificacionDispatcherService, n8nService);
        uuidDonante = UUID.randomUUID();
        nombreDonante = "Marcos";
        contacto = new Contacto(1L, "donante@mail.com", "MAIL");
    }

    // Donante con contacto, parado en la primera misión de la categoría indicada.
    private Donante donanteEn(Categoria categoria) {
        Donante donante = new Donante(uuidDonante, nombreDonante, categoria, 0, new ArrayList<>());
        donante.agregarContacto(contacto);
        return donante;
    }

    private DonacionesPorUUIDDTO donacionesDe(int cantidadBienes) {
        DonacionIndependienteDTO dto = new DonacionIndependienteDTO(
                UUID.randomUUID(), uuidDonante, cantidadBienes, LocalDate.now(), 1L);
        return new DonacionesPorUUIDDTO(uuidDonante, List.of(dto));
    }

    // ================================================================ actualizarProgreso

    @Test
    void actualizarProgreso_conDonanteInexistente_lanzaDonanteNotFound() {
        when(donanteRepository.findById(uuidDonante)).thenReturn(Optional.empty());

        assertThrows(DonanteNotFoundException.class, () -> gestor.actualizarProgreso(donacionesDe(3)));

        verify(donanteRepository, never()).save(any());
        verifyNoInteractions(notificacionDispatcherService, n8nService);
    }

    @Test
    void actualizarProgreso_sinCompletarLaMision_guardaElProgresoYNoNotificaNadaNiOtorgaInsignias() {
        Mision mision = new MisionHabilDonador("Hábil donador", 3, "bienes");
        Donante donante = donanteEn(new Categoria("Bronce", new ArrayList<>(List.of(mision)), null));
        when(donanteRepository.findById(uuidDonante)).thenReturn(Optional.of(donante));

        gestor.actualizarProgreso(donacionesDe(2)); // necesita 3, dona 2

        assertEquals(2, donante.getProgresoActual());
        assertTrue(donante.getInsignias().isEmpty());
        assertEquals(0, donante.getIndiceMisionActual());
        assertEquals(1, donante.getDonaciones().size());
        verify(donanteRepository).save(donante);
        verifyNoInteractions(notificacionDispatcherService, n8nService);
    }

    @Test
    void actualizarProgreso_completandoLaMision_otorgaInsigniaYNotificaAlDonanteYAN8n() {
        Mision mision = new MisionHabilDonador("Hábil donador", 3, "bienes");
        Donante donante = donanteEn(new Categoria("Bronce", new ArrayList<>(List.of(mision)), null));
        when(donanteRepository.findById(uuidDonante)).thenReturn(Optional.of(donante));

        gestor.actualizarProgreso(donacionesDe(3));

        assertEquals(1, donante.getInsignias().size());
        assertSame(mision, donante.getInsignias().get(0).getMision());
        assertEquals(1, donante.getIndiceMisionActual(), "debería pasar a la siguiente misión");
        verify(notificacionDispatcherService).notificar(donante.getContactos(), "Has conseguido la insignia Hábil donador", uuidDonante);
        verify(n8nService).notificar("Marcos", "Bronce", "Ha conseguido la insignia Hábil donador");
        verify(donanteRepository).save(donante);
    }

    @Test
    void actualizarProgreso_alCompletarTodasLasMisiones_promueveALaSiguienteCategoria() {
        Mision misionPlata = new MisionHabilDonador("Misión plata", 3, "bienes");
        Categoria plata = new Categoria("Plata", new ArrayList<>(List.of(misionPlata)), null);
        Mision misionBronce = new MisionHabilDonador("Misión bronce", 3, "bienes");
        Categoria bronce = new Categoria("Bronce", new ArrayList<>(List.of(misionBronce)), plata);
        Donante donante = donanteEn(bronce);
        when(donanteRepository.findById(uuidDonante)).thenReturn(Optional.of(donante));

        gestor.actualizarProgreso(donacionesDe(5)); // alcanza para las dos misiones

        assertSame(plata, donante.getCategoriaActual());
        assertEquals(2, donante.getInsignias().size());

        // El orden importa: insignia de bronce -> promoción -> insignia de plata
        InOrder orden = inOrder(notificacionDispatcherService);
        orden.verify(notificacionDispatcherService).notificar(anyList(), eq("Has conseguido la insignia Misión bronce"), eq(uuidDonante));
        orden.verify(notificacionDispatcherService).notificar(anyList(), eq("Has sido promovido a la categoría Plata"), eq(uuidDonante));
        orden.verify(notificacionDispatcherService).notificar(anyList(), eq("Has conseguido la insignia Misión plata"), eq(uuidDonante));
    }

    // ================================================================ rankingMensual

    @Test
    void rankingMensual_siYaExisteElRankingDelMesAnterior_loDevuelveSinRecalcular() {
        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        Donante primero = donanteEn(null);
        Donante segundo = new Donante(UUID.randomUUID(), nombreDonante, null, 0, new ArrayList<>());
        // La firma del repositorio es findByAnioAndMes(anio, mes)
        when(rankingRepository.findByAnioAndMes(mesAnterior.getYear(), mesAnterior.getMonthValue()))
                .thenReturn(Optional.of(new Ranking(mesAnterior.getYear(), mesAnterior.getMonthValue(), List.of(primero, segundo))));

        RankingResponseDTO ranking = gestor.rankingMensual();

        assertEquals(mesAnterior.getYear(), ranking.anio());
        assertEquals(mesAnterior.getMonthValue(), ranking.mes());
        assertEquals(2, ranking.posiciones().size());
        assertEquals(primero.getUuid(), ranking.posiciones().get(0).uuid());
        assertEquals(segundo.getUuid(), ranking.posiciones().get(1).uuid());
        verify(donanteRepository, never()).obtenerRankingDonantesMes(any(), any());
        verify(rankingRepository, never()).save(any());
    }

    @Test
    void rankingMensual_siNoExisteElRankingDelMesAnterior_loCalculaYLoGuardaRespetandoElOrden() {
        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        LocalDate inicioMes = mesAnterior.atDay(1);
        Donante primero = donanteEn(null);
        Donante segundo = new Donante(UUID.randomUUID(), nombreDonante, null, 0, new ArrayList<>());
        when(rankingRepository.findByAnioAndMes(mesAnterior.getYear(), mesAnterior.getMonthValue())).thenReturn(Optional.empty());
        when(donanteRepository.obtenerRankingDonantesMes(inicioMes, inicioMes.plusMonths(1)))
                .thenReturn(List.of(primero, segundo));

        RankingResponseDTO ranking = gestor.rankingMensual();

        assertEquals(2, ranking.posiciones().size());
        assertEquals(primero.getUuid(), ranking.posiciones().get(0).uuid());
        assertEquals(segundo.getUuid(), ranking.posiciones().get(1).uuid());

        ArgumentCaptor<Ranking> guardado = ArgumentCaptor.forClass(Ranking.class);
        verify(rankingRepository).save(guardado.capture());
        assertEquals(mesAnterior.getYear(), guardado.getValue().getAnio());
        assertEquals(mesAnterior.getMonthValue(), guardado.getValue().getMes());
        assertEquals(2, guardado.getValue().getDonantes().size());
    }

    @Test
    void rankingMensual_noUsaElMesEnCurso() {
        YearMonth mesActual = YearMonth.now();
        when(rankingRepository.findByAnioAndMes(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(donanteRepository.obtenerRankingDonantesMes(any(), any())).thenReturn(List.of());

        gestor.rankingMensual();

        verify(rankingRepository, never()).findByAnioAndMes(mesActual.getYear(), mesActual.getMonthValue());
        verify(donanteRepository).obtenerRankingDonantesMes(mesActual.minusMonths(1).atDay(1), mesActual.atDay(1));
    }

    @Test
    void rankingMensual_cuentaSoloLasInsigniasDelMesAnterior() {
        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        Donante donante = new Donante(UUID.randomUUID(), nombreDonante, null, 0, new ArrayList<>(List.of(
                new Insignia(mesAnterior.atDay(1), null),
                new Insignia(mesAnterior.atEndOfMonth(), null),
                new Insignia(mesAnterior.plusMonths(1).atDay(1), null),   // mes en curso: no cuenta
                new Insignia(mesAnterior.minusMonths(1).atEndOfMonth(), null))));
        when(rankingRepository.findByAnioAndMes(mesAnterior.getYear(), mesAnterior.getMonthValue()))
                .thenReturn(Optional.of(new Ranking(mesAnterior.getYear(), mesAnterior.getMonthValue(), List.of(donante))));

        RankingResponseDTO.Posicion posicion = gestor.rankingMensual().posiciones().getFirst();

        assertEquals(1, posicion.posicion());
        assertEquals(nombreDonante, posicion.nombre());
        assertEquals(2, posicion.insignias());
    }

    @Test
    void rankingMensual_deUnMesCerradoPedido_usaEseMes() {
        YearMonth pedido = YearMonth.now().minusMonths(3);
        when(rankingRepository.findByAnioAndMes(pedido.getYear(), pedido.getMonthValue())).thenReturn(Optional.empty());
        when(donanteRepository.obtenerRankingDonantesMes(pedido.atDay(1), pedido.plusMonths(1).atDay(1))).thenReturn(List.of());

        RankingResponseDTO ranking = gestor.rankingMensual(pedido.getYear(), pedido.getMonthValue());

        assertEquals(pedido.getYear(), ranking.anio());
        assertEquals(pedido.getMonthValue(), ranking.mes());
        ArgumentCaptor<Ranking> guardado = ArgumentCaptor.forClass(Ranking.class);
        verify(rankingRepository).save(guardado.capture());
        assertEquals(pedido.getMonthValue(), guardado.getValue().getMes());
    }

    @Test
    void rankingMensual_sinAnioNiMes_esElDelMesAnterior() {
        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        when(rankingRepository.findByAnioAndMes(mesAnterior.getYear(), mesAnterior.getMonthValue())).thenReturn(Optional.empty());
        when(donanteRepository.obtenerRankingDonantesMes(any(), any())).thenReturn(List.of());

        RankingResponseDTO ranking = gestor.rankingMensual(null, null);

        assertEquals(mesAnterior.getYear(), ranking.anio());
        assertEquals(mesAnterior.getMonthValue(), ranking.mes());
    }

    @Test
    void rankingMensual_delMesEnCursoOFuturo_esInvalidoYNoCalculaNada() {
        YearMonth actual = YearMonth.now();
        YearMonth siguiente = actual.plusMonths(1);
        YearMonth anioQueViene = actual.plusYears(1);

        assertThrows(MesDeRankingInvalidoException.class, () -> gestor.rankingMensual(actual.getYear(), actual.getMonthValue()));
        assertThrows(MesDeRankingInvalidoException.class, () -> gestor.rankingMensual(siguiente.getYear(), siguiente.getMonthValue()));
        assertThrows(MesDeRankingInvalidoException.class, () -> gestor.rankingMensual(anioQueViene.getYear(), 1));
        verifyNoInteractions(rankingRepository, donanteRepository);
    }

    @Test
    void rankingMensual_conParametrosIncompletosOFueraDeRango_esInvalido() {
        int anioPasado = YearMonth.now().getYear() - 1;

        assertThrows(MesDeRankingInvalidoException.class, () -> gestor.rankingMensual(anioPasado, null));
        assertThrows(MesDeRankingInvalidoException.class, () -> gestor.rankingMensual(null, 5));
        assertThrows(MesDeRankingInvalidoException.class, () -> gestor.rankingMensual(anioPasado, 0));
        assertThrows(MesDeRankingInvalidoException.class, () -> gestor.rankingMensual(anioPasado, 13));
        assertThrows(MesDeRankingInvalidoException.class, () -> gestor.rankingMensual(Integer.MIN_VALUE, 5));
        verifyNoInteractions(rankingRepository, donanteRepository);
    }

    // ================================================================ donantes

    @Test
    void getDonantes_devuelveSoloLosDonantesActivos() {
        Donante activo = donanteEn(null);
        when(donanteRepository.findByActivo(true)).thenReturn(List.of(activo));

        List<DonanteResponseDTO> donantes = gestor.getDonantes();

        assertEquals(1, donantes.size());
        assertEquals(uuidDonante, donantes.get(0).getUuid());
    }

    @Test
    void getDonante_inexistente_lanzaDonanteNotFound() {
        when(donanteRepository.findById(uuidDonante)).thenReturn(Optional.empty());

        assertThrows(DonanteNotFoundException.class, () -> gestor.getDonante(uuidDonante));
    }

    @Test
    void crearDonante_asignaLaCategoriaInicialYLoGuardaSinInsigniasNiProgreso() {
        Categoria inicial = new Categoria("Colaborador", new ArrayList<>(), null);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(inicial));
        when(donanteRepository.save(any(Donante.class))).thenAnswer(inv -> inv.getArgument(0));

        DonanteResponseDTO respuesta = gestor.crearDonante(new DonanteRequestDTO(uuidDonante, nombreDonante));

        ArgumentCaptor<Donante> guardado = ArgumentCaptor.forClass(Donante.class);
        verify(donanteRepository).save(guardado.capture());
        assertEquals(uuidDonante, guardado.getValue().getUuid());
        assertSame(inicial, guardado.getValue().getCategoriaActual());
        assertEquals(0, guardado.getValue().getIndiceMisionActual());
        assertTrue(guardado.getValue().getInsignias().isEmpty());
        assertTrue(guardado.getValue().mostrarInsignias());
        assertEquals(uuidDonante, respuesta.getUuid());
    }

    @Test
    void crearDonante_sinCategoriaInicialCargada_lanzaCategoriaNotFound() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(CategoriaNotFoundException.class,
                () -> gestor.crearDonante(new DonanteRequestDTO(uuidDonante, nombreDonante)));

        verify(donanteRepository, never()).save(any());
    }

    @Test
    void eliminarDonante_haceUnaBajaLogicaYLoGuarda() {
        Donante donante = donanteEn(null);
        when(donanteRepository.findById(uuidDonante)).thenReturn(Optional.of(donante));

        gestor.eliminarDonante(uuidDonante);

        assertFalse(donante.isActivo());
        verify(donanteRepository).save(donante);
        verify(donanteRepository, never()).delete(any());
        verify(donanteRepository, never()).deleteById(any());
    }

    @Test
    void cambiarMostrarInsignia_actualizaLaPreferenciaYGuarda() {
        Donante donante = donanteEn(null);
        when(donanteRepository.findById(uuidDonante)).thenReturn(Optional.of(donante));

        gestor.cambiarMostrarInsignia(uuidDonante, false);

        assertFalse(donante.mostrarInsignias());
        verify(donanteRepository).save(donante);
    }

    // ================================================================ marcarEntregada

    @Test
    void marcarEntregada_conDonacionInexistente_lanzaDonacionNotFound() {
        UUID uuidDonacion = UUID.randomUUID();
        when(donacionRepository.findById(uuidDonacion)).thenReturn(Optional.empty());

        assertThrows(DonacionNotFoundException.class, () -> gestor.marcarEntregada(uuidDonacion));
    }

    @Test
    void marcarEntregada_siYaEstabaEntregada_lanzaExcepcionYNoGuardaNada() {
        UUID uuidDonacion = UUID.randomUUID();
        DonacionIndependiente yaEntregada = new DonacionIndependiente(uuidDonacion, 1L, donanteEn(null), 2, true, LocalDate.now());
        when(donacionRepository.findById(uuidDonacion)).thenReturn(Optional.of(yaEntregada));

        assertThrows(DonacionIndependienteYaEntregadaException.class, () -> gestor.marcarEntregada(uuidDonacion));

        verify(donacionRepository, never()).save(any());
        verify(donanteRepository, never()).save(any());
    }

    @Test
    void marcarEntregada_marcaLaDonacionYHaceProgresarAlDonante() {
        Mision mision = new MisionDonacionExitosa("Primera entrega", 1, "entregas");
        Donante donante = donanteEn(new Categoria("Bronce", new ArrayList<>(List.of(mision)), null));
        UUID uuidDonacion = UUID.randomUUID();
        DonacionIndependiente donacion = new DonacionIndependiente(uuidDonacion, 1L, donante, 2, false, LocalDate.now());
        when(donacionRepository.findById(uuidDonacion)).thenReturn(Optional.of(donacion));

        gestor.marcarEntregada(uuidDonacion);

        assertTrue(donacion.getEntregada());
        verify(donacionRepository).save(donacion);
        assertEquals(1, donante.getInsignias().size(), "una entrega exitosa completa la misión de cantidad 1");
        verify(notificacionDispatcherService).notificar(donante.getContactos(), "Has conseguido la insignia Primera entrega", uuidDonante);
        verify(donanteRepository).save(donante);
    }

    // ================================================================ contactos

    @Test
    void agregarContacto_aUnDonanteInexistente_lanzaDonanteNotFound() {
        when(donanteRepository.findById(uuidDonante)).thenReturn(Optional.empty());

        assertThrows(DonanteNotFoundException.class,
                () -> gestor.agregarContacto(uuidDonante, new ContactoRequestDTO(5L, "1122334455", "SMS")));
    }

    @Test
    void agregarContacto_loSumaAlDonanteYLoGuarda() {
        Donante donante = donanteEn(null);
        when(donanteRepository.findById(uuidDonante)).thenReturn(Optional.of(donante));

        Contacto nuevo = gestor.agregarContacto(uuidDonante, new ContactoRequestDTO(5L, "1122334455", "SMS"));

        assertEquals(5L, nuevo.getId());
        assertEquals("1122334455", nuevo.getDireccion());
        assertEquals("SMS", nuevo.getTipoContacto());
        assertEquals(2, donante.getContactos().size());
        verify(donanteRepository).save(donante);
    }

    @Test
    void eliminarContacto_inexistente_lanzaContactoNotFound() {
        when(contactoRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(ContactoNotFoundException.class, () -> gestor.eliminarContacto(9L));

        verify(contactoRepository, never()).deleteById(any());
    }

    @Test
    void eliminarContacto_existente_loBorraYLoDevuelve() {
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contacto));

        Contacto eliminado = gestor.eliminarContacto(1L);

        assertSame(contacto, eliminado);
        verify(contactoRepository).deleteById(1L);
    }

    // ================================================================ misiones

    @Test
    void agregarMision_laGuardaEnElRepositorio() {
        Mision mision = new MisionHabilDonador("Nueva", 4, "bienes");

        gestor.agregarMision(mision);

        verify(misionRepository).save(mision);
    }

    @Test
    void getMision_devuelveLaMisionActualDelDonante() {
        Mision mision = new MisionHabilDonador("Hábil donador", 3, "bienes");
        Donante donante = donanteEn(new Categoria("Bronce", new ArrayList<>(List.of(mision)), null));
        when(donanteRepository.findById(uuidDonante)).thenReturn(Optional.of(donante));

        assertSame(mision, gestor.getMision(uuidDonante));
    }
}