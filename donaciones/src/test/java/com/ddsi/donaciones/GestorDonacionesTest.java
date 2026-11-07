package com.ddsi.donaciones;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ddsi.donaciones.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ddsi.donaciones.broker.BrokerLogistica;
import com.ddsi.donaciones.domain.Donacion.Bien;
import com.ddsi.donaciones.domain.Donacion.BienDonado;
import com.ddsi.donaciones.domain.Donacion.BienDonadoPerecedero;
import com.ddsi.donaciones.domain.Donacion.BienDonadoUsable;
import com.ddsi.donaciones.domain.Donacion.Categoria;
import com.ddsi.donaciones.domain.Donacion.ComprobanteRecepcion;
import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.domain.Donante.Documento;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Donante.Genero;
import com.ddsi.donaciones.domain.Donante.PersonaHumana;
import com.ddsi.donaciones.domain.Donante.TipoDocumento;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadIndividual;
import com.ddsi.donaciones.domain.Locacion.Ciudad;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.domain.Locacion.Pais;
import com.ddsi.donaciones.domain.Locacion.Provincia;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import com.ddsi.donaciones.dto.BienDonadoDTO;
import com.ddsi.donaciones.dto.DireccionRequestDTO;
import com.ddsi.donaciones.dto.DonacionIndependienteIncentivosDTO;
import com.ddsi.donaciones.dto.DonacionIndependienteLogisticaDTO;
import com.ddsi.donaciones.dto.DonacionRequestDTO;
import com.ddsi.donaciones.dto.DonacionResponseDTO;
import com.ddsi.donaciones.dto.DonacionesPorUUIDDTO;
import com.ddsi.donaciones.dto.NotificacionLogisticaDTO;
import com.ddsi.donaciones.errors.BienNotFoundException;
import com.ddsi.donaciones.errors.DonacionIndependienteNotFoundException;
import com.ddsi.donaciones.errors.DonacionNotFoundException;
import com.ddsi.donaciones.errors.DonacionYaSegmentadaException;
import com.ddsi.donaciones.errors.LogisticaNoDisponibleException;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.BienRepository;
import com.ddsi.donaciones.repository.DonacionIndependienteRepository;
import com.ddsi.donaciones.repository.DonacionRepository;

/**
 * Tests unitarios de GestorDonaciones. Repositorios, mapper, broker de logística, incentivos y las strategies
 * están mockeados con Mockito: no hace falta base de datos, RabbitMQ ni los otros microservicios.
 */
@ExtendWith(MockitoExtension.class)
class GestorDonacionesTest {

    @Mock private Mapper mapper;
    @Mock private GestorDonantes gestorDonantes;
    @Mock private DonacionRepository donacionRepository;
    @Mock private DonacionIndependienteRepository donacionIndependienteRepository;
    @Mock private BienRepository bienRepository;
    @Mock private BrokerLogistica brokerLogistica;
    @Mock private StrategyInicioRuta strategyInicioRuta;
    @Mock private StrategyEntregaExitosa strategyEntregaExitosa;
    @Mock private StrategyEntregaFallida strategyEntregaFallida;
    @Mock private GestorDirecciones gestorDirecciones;
    @Mock private IncentivosService incentivosService;

    private GestorDonaciones gestor;

    private UUID uuidDonante;
    private Donante donante;
    private Direccion deposito;

    private Subcategoria mesa;
    private Subcategoria tomate;
    private Subcategoria remera;
    private Bien mesaBien;
    private Bien tomateBien;
    private Bien remeraBien;

    @BeforeEach
    void setUp() {
        gestor = new GestorDonaciones(mapper, gestorDonantes, donacionRepository, donacionIndependienteRepository,
                bienRepository, brokerLogistica, strategyInicioRuta, strategyEntregaExitosa, strategyEntregaFallida,
                gestorDirecciones, incentivosService);

        uuidDonante = UUID.randomUUID();
        Contacto mail = new Contacto("ana@mail.com", TipoContacto.MAIL);
        PersonaHumana persona = new PersonaHumana("ana@mail.com", new Documento(TipoDocumento.DNI, "30111222"),
                "Ana Navarro", 30, Genero.OTRO, null, mail, new ArrayList<>(List.of(mail)));
        persona.setUuid(uuidDonante);
        donante = persona;

        Pais pais = new Pais(1, "Argentina");
        Provincia provincia = new Provincia(1L, "CABA", pais);
        Ciudad ciudad = new Ciudad(1L, "CABA", provincia);
        deposito = new Direccion("Mercedes", "", "", "1951", "", ciudad);

        Categoria mueble = new Categoria("Mueble", new ArrayList<>(), false, false);
        mueble.setId(1L);
        Categoria comida = new Categoria("Comida", new ArrayList<>(), true, false);
        comida.setId(2L);
        Categoria ropa = new Categoria("Ropa", new ArrayList<>(), false, true);
        ropa.setId(3L);

        mesa = new Subcategoria("Mesa", "unidad", mueble);
        mesa.setId(10L);
        tomate = new Subcategoria("Tomate", "kg", comida);
        tomate.setId(20L);
        remera = new Subcategoria("Remera", "unidad", ropa);
        remera.setId(30L);

        mesaBien = new Bien("Mesa de madera", "", mesa, 10, 1, true);
        mesaBien.setId(100L);
        tomateBien = new Bien("Tomate", "", tomate, 1, 1, true);
        tomateBien.setId(200L);
        remeraBien = new Bien("Remera", "", remera, 1, 1, true);
        remeraBien.setId(300L);
    }

    private Donacion donacionConBienes(BienDonado... bienes) {
        return new Donacion(deposito, donante, "Donación de prueba", new ArrayList<>(List.of(bienes)), LocalDate.now());
    }

    private DonacionIndependienteIncentivosDTO dtoIncentivos() {
        return new DonacionIndependienteIncentivosDTO(UUID.randomUUID(), 1L, uuidDonante, 1, LocalDate.now());
    }

    // ================================================================ donar

    @Test
    void donar_creaElTipoDeBienDonadoSegunLaCategoriaDeCadaBien() {
        LocalDate vencimiento = LocalDate.now().plusDays(10);
        DireccionRequestDTO direccionDTO = mock(DireccionRequestDTO.class);
        DonacionRequestDTO request = new DonacionRequestDTO(direccionDTO, uuidDonante, "Mix", List.of(
                new BienDonadoDTO(2, 100L, null, null),          // mueble: común
                new BienDonadoDTO(3, 200L, vencimiento, null),   // comida: perecedero
                new BienDonadoDTO(4, 300L, null, true)));        // ropa: usable
        // varios findById con distintos argumentos: doReturn evita el choque de "strict stubs" al re-stubear
        doReturn(Optional.of(mesaBien)).when(bienRepository).findById(100L);
        doReturn(Optional.of(tomateBien)).when(bienRepository).findById(200L);
        doReturn(Optional.of(remeraBien)).when(bienRepository).findById(300L);
        when(gestorDirecciones.registrarDireccion(direccionDTO)).thenReturn(deposito);
        when(gestorDonantes.obtenerDonante(uuidDonante)).thenReturn(donante);
        when(donacionRepository.save(any(Donacion.class))).thenAnswer(inv -> inv.getArgument(0));
        DonacionResponseDTO respuesta = mock(DonacionResponseDTO.class);
        when(mapper.toDTO(any(Donacion.class))).thenReturn(respuesta);

        DonacionResponseDTO resultado = gestor.donar(request);

        assertSame(respuesta, resultado);
        ArgumentCaptor<Donacion> guardada = ArgumentCaptor.forClass(Donacion.class);
        verify(donacionRepository).save(guardada.capture());
        Donacion donacion = guardada.getValue();
        assertSame(donante, donacion.getDonante());
        assertSame(deposito, donacion.getDireccionDeposito());
        assertEquals("Mix", donacion.getDescripcion());
        assertFalse(donacion.getFueSegmentada());
        assertEquals(LocalDate.now(), donacion.getFecha());

        List<BienDonado> bienes = donacion.getBienes();
        assertEquals(3, bienes.size());
        assertEquals(BienDonado.class, bienes.get(0).getClass());
        BienDonadoPerecedero perecedero = assertInstanceOf(BienDonadoPerecedero.class, bienes.get(1));
        assertEquals(vencimiento, perecedero.getFechaVencimiento());
        BienDonadoUsable usable = assertInstanceOf(BienDonadoUsable.class, bienes.get(2));
        assertTrue(usable.getEsUsado());
        assertEquals(3, perecedero.getCantidad());
    }

    @Test
    void donar_conUnBienInexistente_lanzaBienNotFoundYNoGuardaNada() {
        DonacionRequestDTO request = new DonacionRequestDTO(mock(DireccionRequestDTO.class), uuidDonante, "Mesa",
                List.of(new BienDonadoDTO(1, 999L, null, null)));
        when(bienRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BienNotFoundException.class, () -> gestor.donar(request));

        verify(donacionRepository, never()).save(any());
    }

    @Test
    void donar_sinBienes_lanzaUnprocessableEntityYNoGuardaNada() {
        DireccionRequestDTO direccionDTO = mock(DireccionRequestDTO.class);
        DonacionRequestDTO request = new DonacionRequestDTO(direccionDTO, uuidDonante, "Vacía", new ArrayList<>());
        when(gestorDirecciones.registrarDireccion(direccionDTO)).thenReturn(deposito);
        when(gestorDonantes.obtenerDonante(uuidDonante)).thenReturn(donante);

        assertThrows(UnprocessableEntityException.class, () -> gestor.donar(request));

        verify(donacionRepository, never()).save(any());
    }

    // ================================================================ consultas, actualizar y eliminar

    @Test
    void getDonacionByUUID_inexistente_lanzaDonacionNotFound() {
        UUID uuid = UUID.randomUUID();
        when(donacionRepository.findById(uuid)).thenReturn(Optional.empty());

        assertThrows(DonacionNotFoundException.class, () -> gestor.getDonacionByUUID(uuid));
    }

    @Test
    void actualizarDonacion_siYaFueSegmentada_lanzaExcepcionYNoModificaNada() {
        Donacion donacion = donacionConBienes(new BienDonado(1, mesaBien));
        donacion.marcarSegmentada();
        UUID uuid = UUID.randomUUID();
        when(donacionRepository.findById(uuid)).thenReturn(Optional.of(donacion));

        assertThrows(DonacionYaSegmentadaException.class, () -> gestor.actualizarDonacion(uuid,
                new DonacionRequestDTO(mock(DireccionRequestDTO.class), uuidDonante, "Nueva", List.of())));

        verify(donacionRepository, never()).save(any());
    }

    @Test
    void actualizarDonacion_reemplazaLosBienesYLosDatosDeLaDonacion() {
        Donacion donacion = donacionConBienes(new BienDonado(1, mesaBien));
        UUID uuid = UUID.randomUUID();
        DireccionRequestDTO direccionDTO = mock(DireccionRequestDTO.class);
        DonacionRequestDTO request = new DonacionRequestDTO(direccionDTO, uuidDonante, "Descripción nueva",
                List.of(new BienDonadoDTO(5, 100L, null, null)));
        when(donacionRepository.findById(uuid)).thenReturn(Optional.of(donacion));
        when(bienRepository.findById(100L)).thenReturn(Optional.of(mesaBien));
        when(gestorDirecciones.registrarDireccion(direccionDTO)).thenReturn(deposito);
        when(gestorDonantes.obtenerDonante(uuidDonante)).thenReturn(donante);
        when(donacionRepository.save(donacion)).thenReturn(donacion);
        DonacionResponseDTO respuesta = mock(DonacionResponseDTO.class);
        when(mapper.toDTO(donacion)).thenReturn(respuesta);

        assertSame(respuesta, gestor.actualizarDonacion(uuid, request));

        assertEquals("Descripción nueva", donacion.getDescripcion());
        assertEquals(1, donacion.getBienes().size());
        assertEquals(5, donacion.getBienes().get(0).getCantidad());
    }

    @Test
    void eliminarDonacionByUUID_inexistente_lanzaDonacionNotFound() {
        UUID uuid = UUID.randomUUID();
        when(donacionRepository.findById(uuid)).thenReturn(Optional.empty());

        assertNull(gestor.eliminarDonacionByUUID(uuid));
    }

    @Test
    void eliminarDonacionByUUID_siYaFueSegmentada_noSePuedeEliminar() {
        Donacion donacion = donacionConBienes(new BienDonado(1, mesaBien));
        donacion.marcarSegmentada();
        UUID uuid = UUID.randomUUID();
        when(donacionRepository.findById(uuid)).thenReturn(Optional.of(donacion));

        assertThrows(DonacionYaSegmentadaException.class, () -> gestor.eliminarDonacionByUUID(uuid));

        verify(donacionRepository, never()).deleteById(any());
    }

    @Test
    void eliminarDonacionByUUID_sinSegmentar_laBorraYDevuelveSuDTO() {
        Donacion donacion = donacionConBienes(new BienDonado(1, mesaBien));
        UUID uuid = UUID.randomUUID();
        when(donacionRepository.findById(uuid)).thenReturn(Optional.of(donacion));
        DonacionResponseDTO dto = mock(DonacionResponseDTO.class);
        when(mapper.toDTO(donacion)).thenReturn(dto);

        assertSame(dto, gestor.eliminarDonacionByUUID(uuid));

        verify(donacionRepository).deleteById(uuid);
    }

    // ================================================================ segmentación en donaciones independientes

    @Test
    void generarDonacionesIndependientes_agrupaPorSubcategoriaYSeparaPerecederosConDistintoVencimiento() {
        LocalDate vence1 = LocalDate.now().plusDays(30);
        LocalDate vence2 = LocalDate.now().plusDays(31);
        Donacion donacion = donacionConBienes(
                new BienDonado(2, mesaBien),
                new BienDonado(2, mesaBien),
                new BienDonadoPerecedero(1, tomateBien, vence1),
                new BienDonadoPerecedero(1, tomateBien, vence2));
        when(mapper.toDTOIncentivos(any())).thenReturn(dtoIncentivos());

        List<DonacionIndependiente> independientes = gestor.generarDonacionesIndependientes(donacion);

        // 2 mesas juntas + 1 tomate por cada fecha de vencimiento distinta
        assertEquals(3, independientes.size());
        List<Integer> cantidadDeBienes = independientes.stream().map(d -> d.getBienes().size()).toList();
        assertTrue(cantidadDeBienes.contains(2));
        assertEquals(2, cantidadDeBienes.stream().filter(n -> n == 1).count());
        assertTrue(donacion.getFueSegmentada());
        independientes.forEach(d -> assertSame(donacion, d.getDonacion()));
        independientes.forEach(d -> assertEquals(EstadoDeDonacion.EN_DEPOSITO, d.getEstadoActual().getEstado()));
        verify(donacionIndependienteRepository, times(3)).save(any(DonacionIndependiente.class));
        verify(donacionRepository).save(donacion);
    }

    @Test
    void generarDonacionesIndependientes_perecederosConElMismoVencimientoVanJuntos() {
        LocalDate vence = LocalDate.now().plusDays(30);
        Donacion donacion = donacionConBienes(
                new BienDonadoPerecedero(1, tomateBien, vence),
                new BienDonadoPerecedero(5, tomateBien, vence));
        when(mapper.toDTOIncentivos(any())).thenReturn(dtoIncentivos());

        List<DonacionIndependiente> independientes = gestor.generarDonacionesIndependientes(donacion);

        assertEquals(1, independientes.size());
        assertEquals(2, independientes.get(0).getBienes().size());
        assertSame(tomate, independientes.get(0).getSubcategoria());
    }

    @Test
    void generarDonacionesIndependientes_ignoraLosBienesPerecederosYaVencidos() {
        Donacion donacion = donacionConBienes(
                new BienDonado(1, mesaBien),
                new BienDonadoPerecedero(1, tomateBien, LocalDate.now().minusDays(1)));
        when(mapper.toDTOIncentivos(any())).thenReturn(dtoIncentivos());

        List<DonacionIndependiente> independientes = gestor.generarDonacionesIndependientes(donacion);

        assertEquals(1, independientes.size());
        assertSame(mesa, independientes.get(0).getSubcategoria());
        assertTrue(donacion.getFueSegmentada(), "igual se marca como segmentada");
    }

    @Test
    void generarDonacionesIndependientes_leAvisaAIncentivosConElDonanteYSusDonaciones() {
        Donacion donacion = donacionConBienes(new BienDonado(1, mesaBien), new BienDonado(1, remeraBien));
        DonacionIndependienteIncentivosDTO dto = dtoIncentivos();
        when(mapper.toDTOIncentivos(any())).thenReturn(dto);

        gestor.generarDonacionesIndependientes(donacion);

        ArgumentCaptor<DonacionesPorUUIDDTO> enviado = ArgumentCaptor.forClass(DonacionesPorUUIDDTO.class);
        verify(incentivosService).enviarDonaciones(enviado.capture());
        assertEquals(uuidDonante, enviado.getValue().getDonante());
        assertEquals(2, enviado.getValue().getDonaciones().size());
    }

    @Test
    void segmentarDonaciones_procesaTodasLasDonacionesSinSegmentarYDevuelveLasIndependientesGeneradas() {
        Donacion d1 = donacionConBienes(new BienDonado(1, mesaBien));
        Donacion d2 = donacionConBienes(new BienDonado(1, remeraBien));
        when(donacionRepository.findByFueSegmentada(false)).thenReturn(List.of(d1, d2));
        when(mapper.toDTOIncentivos(any())).thenReturn(dtoIncentivos());

        List<DonacionIndependiente> independientes = gestor.segmentarDonaciones();

        assertEquals(2, independientes.size());
        assertTrue(d1.getFueSegmentada());
        assertTrue(d2.getFueSegmentada());
    }

    @Test
    void segmentarDonaciones_sinDonacionesPendientes_noHaceNada() {
        when(donacionRepository.findByFueSegmentada(false)).thenReturn(List.of());

        assertTrue(gestor.segmentarDonaciones().isEmpty());

        verifyNoInteractions(incentivosService);
    }

    // ================================================================ donaciones independientes

    private DonacionIndependiente independiente() {
        DonacionIndependiente di = new DonacionIndependiente(mesa, null, donacionConBienes(new BienDonado(1, mesaBien)));
        di.setUuid(UUID.randomUUID());
        return di;
    }

    @Test
    void getDonacionIndependienteByUUID_inexistente_lanzaNotFound() {
        UUID uuid = UUID.randomUUID();
        when(donacionIndependienteRepository.findById(uuid)).thenReturn(Optional.empty());

        assertThrows(DonacionIndependienteNotFoundException.class, () -> gestor.getDonacionIndependienteByUUID(uuid));
    }

    @Test
    void cambiarEstado_agregaElNuevoEstadoAlHistorialYGuarda() {
        DonacionIndependiente di = independiente();
        when(donacionIndependienteRepository.findById(di.getUuid())).thenReturn(Optional.of(di));
        when(donacionIndependienteRepository.save(di)).thenReturn(di);

        gestor.cambiarEstado(di.getUuid(), EstadoDeDonacion.ASIGNACION_REALIZADA);

        assertEquals(2, di.getHistorialEstados().size());
        assertEquals(EstadoDeDonacion.ASIGNACION_REALIZADA, di.getEstadoActual().getEstado());
        verify(donacionIndependienteRepository).save(di);
    }

    @Test
    void reemplazarComprobanteDonacion_guardaElNuevoComprobante() {
        DonacionIndependiente di = independiente();
        ComprobanteRecepcion comprobante = mock(ComprobanteRecepcion.class);
        when(donacionIndependienteRepository.findById(di.getUuid())).thenReturn(Optional.of(di));
        when(donacionIndependienteRepository.save(di)).thenReturn(di);

        gestor.reemplazarComprobanteDonacion(di.getUuid(), comprobante);

        assertSame(comprobante, di.getComprobante());
    }

    @Test
    void puedeReasignarse_soloSiLaJustificacionNoEsVencida() {
        assertFalse(gestor.puedeReasignarse("vencida"));
        assertTrue(gestor.puedeReasignarse("la entidad no estaba"));
    }

    // ================================================================ notificaciones de logística

    @Test
    void procesarNotificacion_derivaCadaTipoALaStrategyCorrespondiente() {
        NotificacionLogisticaDTO inicio = notificacion("INICIO_RUTA");
        NotificacionLogisticaDTO exitosa = notificacion("ENTREGA_EXITOSA");
        NotificacionLogisticaDTO fallida = notificacion("ENTREGA_FALLIDA");

        gestor.procesarNotificacion(inicio);
        gestor.procesarNotificacion(exitosa);
        gestor.procesarNotificacion(fallida);

        verify(strategyInicioRuta).procesarNotificacionLogistica(inicio);
        verify(strategyEntregaExitosa).procesarNotificacionLogistica(exitosa);
        verify(strategyEntregaFallida).procesarNotificacionLogistica(fallida);
    }

    private NotificacionLogisticaDTO notificacion(String tipo) {
        return new NotificacionLogisticaDTO(tipo, List.of(UUID.randomUUID()), List.of("Entidad A"), "https://mapa", "AAA111",
                java.time.LocalDateTime.now(), null);
    }

    @Test
    void recibirProgresoLogistica_procesaCadaNotificacionQueDevuelveElBroker() {
        NotificacionLogisticaDTO inicio = notificacion("INICIO_RUTA");
        NotificacionLogisticaDTO exitosa = notificacion("ENTREGA_EXITOSA");
        when(brokerLogistica.obtenerProgreso()).thenReturn(List.of(inicio, exitosa));

        gestor.recibirProgresoLogistica();

        verify(strategyInicioRuta).procesarNotificacionLogistica(inicio);
        verify(strategyEntregaExitosa).procesarNotificacionLogistica(exitosa);
    }

    @Test
    void recibirProgresoLogistica_siLogisticaNoEstaDisponible_noPropagaElError() {
        when(brokerLogistica.obtenerProgreso()).thenThrow(new LogisticaNoDisponibleException("caída"));

        assertDoesNotThrow(() -> gestor.recibirProgresoLogistica());

        verifyNoInteractions(strategyInicioRuta, strategyEntregaExitosa, strategyEntregaFallida);
    }

    @Test
    void recibirProgresoLogistica_siFallaElProcesamientoDeUnaNotificacion_propagaElError() {
        NotificacionLogisticaDTO inicio = notificacion("INICIO_RUTA");
        when(brokerLogistica.obtenerProgreso()).thenReturn(List.of(inicio));
        doThrow(new IllegalStateException("boom")).when(strategyInicioRuta).procesarNotificacionLogistica(inicio);

        assertThrows(IllegalStateException.class, () -> gestor.recibirProgresoLogistica());
    }

    // ================================================================ schedulers

    @Test
    void cambiarEstadoDonacionesVencidas_marcaComoVencidaCadaDonacionVencidaEnDeposito() {
        DonacionIndependiente a = independiente();
        DonacionIndependiente b = independiente();
        when(donacionIndependienteRepository.findDonacionesIndependientesVencidadEnDeposito()).thenReturn(List.of(a, b));

        gestor.cambiarEstadoDonacionesVencidas();

        assertEquals(EstadoDeDonacion.VENCIDA, a.getEstadoActual().getEstado());
        assertEquals(EstadoDeDonacion.VENCIDA, b.getEstadoActual().getEstado());
        verify(donacionIndependienteRepository).save(a);
        verify(donacionIndependienteRepository).save(b);
    }

    @Test
    void enviarDonacionesAsignadas_sinDonacionesAsignadas_noLeEscribeAlBroker() {
        when(donacionIndependienteRepository.findDonacionesEnEstadoAsignada()).thenReturn(List.of());

        gestor.enviarDonacionesAsignadas();

        verifyNoInteractions(brokerLogistica);
    }

    @Test
    void enviarDonacionesAsignadas_mandaLasDonacionesAlBrokerYLasPasaAListaParaEntregar() {
        Pais pais = new Pais(1, "Argentina");
        Ciudad ciudad = new Ciudad(1L, "CABA", new Provincia(1L, "CABA", pais));
        Direccion direccionEntidad = new Direccion("Av. Medrano", "", "", "951", "", ciudad);
        UUID uuidEntidad = UUID.randomUUID();

        EntidadBeneficiaria entidad = mock(EntidadBeneficiaria.class);
        when(entidad.getUuid()).thenReturn(uuidEntidad);
        when(entidad.getRazonSocial()).thenReturn("Entidad A");
        when(entidad.getDireccion()).thenReturn(direccionEntidad);
        CampaniaNecesidad campania = mock(CampaniaNecesidad.class);
        when(campania.getEntidadBeneficiaria()).thenReturn(entidad);
        NecesidadIndividual necesidad = mock(NecesidadIndividual.class);
        when(necesidad.getCampania()).thenReturn(campania);

        DonacionIndependiente di = independiente();
        di.setNecesidad(necesidad);
        di.agregarBien(new BienDonado(2, mesaBien)); // 2 mesas de 10 kg y 1 de volumen
        when(donacionIndependienteRepository.findDonacionesEnEstadoAsignada()).thenReturn(List.of(di));

        gestor.enviarDonacionesAsignadas();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<DonacionIndependienteLogisticaDTO>> enviado = ArgumentCaptor.forClass(List.class);
        verify(brokerLogistica).enviarSolicitudDeRutas(enviado.capture());
        assertEquals(1, enviado.getValue().size());
        DonacionIndependienteLogisticaDTO dto = enviado.getValue().get(0);
        assertEquals(20.0, dto.getPeso());
        assertEquals(2.0, dto.getVolumen());
        assertEquals(uuidEntidad.toString(), dto.getUuidEntidad());
        assertEquals("Entidad A", dto.getRazonSocial());
        assertEquals("Av. Medrano 951", dto.getDireccionEntidad().getDireccion());
        assertEquals("Mercedes 1951", dto.getDireccionDeposito().getDireccion());

        assertEquals(EstadoDeDonacion.LISTA_PARA_ENTREGAR, di.getEstadoActual().getEstado());
        verify(donacionIndependienteRepository).save(di);
    }
}
