package com.ddsi.donaciones.service;

import com.ddsi.donaciones.metricas.MetricasNegocio;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.*;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.domain.Locacion.Direccion;
import com.ddsi.donaciones.broker.BrokerLogistica;
import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.errors.*;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.BienRepository;
import com.ddsi.donaciones.repository.DonacionIndependienteRepository;
import com.ddsi.donaciones.repository.DonacionRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class GestorDonaciones {
    private final DonacionRepository donacionRepository;
    private final DonacionIndependienteRepository donacionIndependienteRepository;
    private final BienRepository bienRepository;
    private final Mapper mapper;
    private final GestorDonantes gestorDonantes;
    private final BrokerLogistica brokerLogistica;
    private final Map<TipoNotificacion, StrategyNotificacionLogistica> strategies;
    private final GestorDirecciones gestorDirecciones;
    private final IncentivosService incentivosService;
    // @Value("${servicios.logistica.direccion}")
    // private String logisticaDireccionBase;
    @Value("${servicios.notificaciones.direccion}")
    private String notificacionesDireccionBase;

    @Autowired
    public GestorDonaciones(Mapper mapper, @Lazy GestorDonantes gestorDonantes, DonacionRepository donacionRepository, DonacionIndependienteRepository donacionIndependienteRepository,
                            BienRepository bienRepository, BrokerLogistica brokerLogistica, StrategyInicioRuta strategyInicioRuta, StrategyEntregaExitosa strategyEntregaExitosa,
                            StrategyEntregaFallida strategyEntregaFallida, GestorDirecciones gestorDirecciones, IncentivosService incentivosService) {
        this.donacionRepository = donacionRepository;
        this.donacionIndependienteRepository = donacionIndependienteRepository;
        this.bienRepository = bienRepository;
        this.mapper = mapper;
        this.gestorDonantes = gestorDonantes;
        this.brokerLogistica = brokerLogistica;
        this.strategies = Map.of(TipoNotificacion.INICIO_RUTA, strategyInicioRuta, TipoNotificacion.ENTREGA_EXITOSA, strategyEntregaExitosa, TipoNotificacion.ENTREGA_FALLIDA, strategyEntregaFallida);
        this.gestorDirecciones = gestorDirecciones;
        this.incentivosService = incentivosService;
    }

    //CRUD Donacion
    @Transactional
    public DonacionResponseDTO donar(DonacionRequestDTO dto) {
        ArrayList<BienDonado> bienes = new ArrayList<>();

        for (BienDonadoDTO bienDonadodto : dto.getBienes()) {
            Bien bien = bienRepository.findById(bienDonadodto.getBien()).orElseThrow(BienNotFoundException::new);
            Categoria cat = bien.getSubcategoria().getCategoria();
            if (cat.getEsPerecedero()) {
                bienes.add(new BienDonadoPerecedero(bienDonadodto.getCantidad(), bien, bienDonadodto.getFoto(), bienDonadodto.getFechaVencimiento()));
            } else if (cat.getEsUsable()) {
                bienes.add(new BienDonadoUsable(bienDonadodto.getCantidad(), bien, bienDonadodto.getFoto(), bienDonadodto.getEsUsado()));
            } else {
                bienes.add(new BienDonado(bienDonadodto.getCantidad(), bien, bienDonadodto.getFoto()));
            }
        }

        Donacion donacion = new Donacion(
                gestorDirecciones.registrarDireccion(dto.getDireccionDeposito()),
                gestorDonantes.obtenerDonante(dto.getDonante()),
                dto.getDescripcion(),
                bienes,
                LocalDate.now()
        );
        DonacionResponseDTO respuesta = mapper.toDTO(donacionRepository.save(donacion));
        MetricasNegocio.donacionRegistrada();
        return respuesta;
    }

    public List<DonacionResponseDTO> getDonacionesConImagenesUltimoMes() {
        LocalDate desde = LocalDate.now().minusMonths(1);
        return donacionRepository.findConImagenesDesde(desde).stream()
                .map(mapper::toDTO)
                .toList();
    }

    public List<DonacionResponseDTO> getDonaciones() {
        return donacionRepository.findAll().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public Donacion getDonacionByUUID(UUID uuid) {
        return donacionRepository.findById(uuid).orElseThrow(DonacionNotFoundException::new);
    }

    public List<Donacion> getDonacionesByDonante(Donante donante) {
        return donacionRepository.findByDonante(donante);
    }

    @Transactional
    public DonacionResponseDTO actualizarDonacion(UUID uuid, DonacionRequestDTO dto) {
        Donacion donacion = this.getDonacionByUUID(uuid);

        if (donacion.getFueSegmentada()) throw new DonacionYaSegmentadaException();

        ArrayList<BienDonado> bienesListitos = new ArrayList<>();
        for (BienDonadoDTO bienDonadodto : dto.getBienes()) {
            Bien bien = bienRepository.findById(bienDonadodto.getBien()).orElseThrow(BienNotFoundException::new);
            Categoria cat = bien.getSubcategoria().getCategoria();
            if (cat.getEsPerecedero()) {
                bienesListitos.add(new BienDonadoPerecedero(bienDonadodto.getCantidad(), bien, null, bienDonadodto.getFechaVencimiento()));
            } else if (cat.getEsUsable()) {
                bienesListitos.add(new BienDonadoUsable(bienDonadodto.getCantidad(), bien, null, bienDonadodto.getEsUsado()));
            } else {
                bienesListitos.add(new BienDonado(bienDonadodto.getCantidad(), bien, null));
            }
        }

        donacion.getBienes().clear();
        donacion.getBienes().addAll(bienesListitos);
        donacion.setDireccionDeposito(gestorDirecciones.registrarDireccion(dto.getDireccionDeposito()));
        donacion.setDonante(gestorDonantes.obtenerDonante(dto.getDonante()));
        donacion.setDescripcion(dto.getDescripcion());
        return mapper.toDTO(donacionRepository.save(donacion));
    }

    public DonacionResponseDTO eliminarDonacionByUUID(UUID uuid) {
        Donacion d = donacionRepository.findById(uuid).orElse(null);
        if (d!= null && d.getFueSegmentada()) throw new DonacionYaSegmentadaException();
        donacionRepository.deleteById(uuid);
        return mapper.toDTO(d);
    }

    //GET/PUT Donacion Independiente
    public List<DonacionIndependienteDTO> getDonacionesIndependientes(Boolean asignadas) {
        return donacionIndependienteRepository.findByAsignada(asignadas).stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public List<DonacionIndependienteDTO> getDonacionesIndependientesEnDeposito() {
        return donacionIndependienteRepository.findDonacionesEnDeposito().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public DonacionIndependienteDTO getDonacionIndependienteByUUIDDTO(UUID uuid) {
        return mapper.toDTO(this.getDonacionIndependienteByUUID(uuid));
    }

    public DonacionIndependiente getDonacionIndependienteByUUID(UUID uuid) {
        return donacionIndependienteRepository.findById(uuid).orElseThrow(DonacionIndependienteNotFoundException::new);
    }

    public DonacionIndependienteDTO reemplazarComprobanteDonacion(UUID uuid, ComprobanteRecepcion comprobanteRecepcion) {
        DonacionIndependiente donacion = this.getDonacionIndependienteByUUID(uuid);
        donacion.setComprobante(comprobanteRecepcion);
        return mapper.toDTO(donacionIndependienteRepository.save(donacion));
    }

    public DonacionIndependienteDTO cambiarEstado(UUID uuid, EstadoDeDonacion estado) {
        DonacionIndependiente donacion = this.getDonacionIndependienteByUUID(uuid);
        donacion.cambiarEstado(new EstadoDonacion(estado, LocalDateTime.now()));
        return mapper.toDTO(donacionIndependienteRepository.save(donacion));
    }

    public DonacionIndependienteDTO cambiarEstadoFallida(UUID uuid, String justificacion) {
        DonacionIndependiente donacion = this.getDonacionIndependienteByUUID(uuid);
        donacion.cambiarEstado(new EstadoEntregaFallida(LocalDateTime.now(), justificacion));
        return mapper.toDTO(donacionIndependienteRepository.save(donacion));
    }

    //OTROS
    public boolean puedeReasignarse(String justificacion) {
        return !justificacion.toLowerCase().contentEquals("vencida");
    }

    public void procesarNotificacion(NotificacionLogisticaDTO notificacion) {
        StrategyNotificacionLogistica st = strategies.get(notificacion.getTipoNotificacion());
        if (st == null) throw new StrategyNotificacionLogisticaNotFoundException();
        st.procesarNotificacionLogistica(notificacion);
    }

    @Transactional
    public List<DonacionIndependiente> generarDonacionesIndependientes(Donacion donacion) {
        ArrayList<DonacionIndependiente> donacionesInd = new ArrayList<>();

        for (BienDonado bien : donacion.getBienes()) {//para vencidos
            if (bien instanceof BienDonadoPerecedero bienPerecedero && bienPerecedero.estaVencido()) {
                continue;
            }

            Subcategoria sc = bien.getBien().getSubcategoria();

            DonacionIndependiente donacionInd =
                    donacionesInd
                            .stream()
                            .filter(
                                    d -> d.getSubcategoria().getId().equals(sc.getId())
                                            && (
                                            !sc.getCategoria().getEsPerecedero()
                                                    || !d.getSubcategoria().getCategoria().getEsPerecedero()
                                                    || ((BienDonadoPerecedero) d.getBienes().getFirst()).getFechaVencimiento().equals(((BienDonadoPerecedero) bien).getFechaVencimiento())
                                    )
                            )
                            .findFirst()
                            .orElse(null); // Devuelve el objeto si lo encuentra, o null si no

            if (donacionInd == null) {
                donacionInd = new DonacionIndependiente(sc, null, donacion);
                donacionesInd.add(donacionInd);
            }

            donacionInd.agregarBien(bien);
        }

        donacion.marcarSegmentada();
        donacionesInd.forEach(donacionIndependienteRepository::save);
        donacionRepository.save(donacion);

        // una vez creadas las donaciones independientes a partir de la donacion de un donante,
        // se actualiza el progreso con incentivos
        try {
            DonacionesPorUUIDDTO donacionesPorUUID = new DonacionesPorUUIDDTO(
                    donacion.getDonante().getId(),
                    donacionesInd.stream().map(mapper::toDTOIncentivos).toList()
            );
            incentivosService.enviarDonaciones(donacionesPorUUID);
        } catch (ErrorConexionConIncentivosException e) {
            donacionIndependienteRepository.deleteAll(donacionesInd);
            donacion.setFueSegmentada(false);
            donacionRepository.save(donacion);
            throw e;
        }

        return donacionesInd;
    }

    public DonacionIndependienteDTO cambiarEstadoVencida(UUID donacionIndependienteUUID) {
        DonacionIndependiente di = this.getDonacionIndependienteByUUID(donacionIndependienteUUID);
        di.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.VENCIDA, LocalDateTime.now()));
        donacionIndependienteRepository.save(di);
        return mapper.toDTO(di);
    }

    //SCHEDULERS
    @Scheduled(cron="0 0 0 * * *")
    public List<DonacionIndependiente> segmentarDonaciones() {
        List<Donacion> donaciones = donacionRepository.findByFueSegmentada(false);
        return donaciones.stream().flatMap(d -> this.generarDonacionesIndependientes(d).stream()).toList();
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void enviarDonacionesAsignadas(){
        ArrayList<DonacionIndependiente> donacionesAsignadas = new ArrayList<>(donacionIndependienteRepository.findDonacionesEnEstadoAsignada());

        ArrayList<DonacionIndependienteLogisticaDTO> request =
                (donacionesAsignadas.isEmpty())
                        ? new ArrayList<>()
                        : donacionesAsignadas.stream().map(d -> {
                    Direccion direccionEB = d.getNecesidad().getCampania().getEntidadBeneficiaria().getDireccion();
                    Direccion direccionDeposito = d.getDonacion().getDireccionDeposito();

                    return new DonacionIndependienteLogisticaDTO(
                            d.getUuid(),
                            d.pesoTotal(),
                            d.volumenTotal(),
                            d.getNecesidad().getCampania().getEntidadBeneficiaria().getUuid(),
                            d.getDonacion().getDonante().getId(),
                            d.getNecesidad().getCampania().getEntidadBeneficiaria().getRazonSocial(),
                            new DireccionLogisticaDTO(
                                    direccionEB.getUuid(),
                                    direccionEB.getCallePrincipal() + " " + direccionEB.getAltura(),
                                    direccionEB.getCiudad().getNombre(),
                                    direccionEB.getCiudad().getProvincia().getPais().getNombre(),
                                    direccionEB.getLatitud(),
                                    direccionEB.getLongitud()
                            ),
                            new DireccionLogisticaDTO(
                                    direccionDeposito.getUuid(),
                                    direccionDeposito.getCallePrincipal() + " " + direccionDeposito.getAltura(),
                                    direccionDeposito.getCiudad().getNombre(),
                                    direccionDeposito.getCiudad().getProvincia().getPais().getNombre(),
                                    direccionDeposito.getLatitud(),
                                    direccionDeposito.getLongitud()
                            )
                    );
                }).collect(Collectors.toCollection(ArrayList::new));
        System.out.println("----------------- Manda: " + request.size() + " donaciones a calcular ruta");

        // restClient
        //         .post()
        //         .uri(this.logisticaDireccionBase + "/rutas")
        //         .contentType(MediaType.APPLICATION_JSON)
        //         .body(request)
        //         .retrieve()
        //         .toBodilessEntity();

        String instanciaLogistica = brokerLogistica.enviarSolicitudDeRutas(request);
        System.out.println("Instancia utilizada: " + instanciaLogistica);

        donacionesAsignadas.forEach(d -> {
            d.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.LISTA_PARA_ENTREGAR, LocalDateTime.now()));
            donacionIndependienteRepository.save(d);
        });
    }

    @Scheduled(cron = "0 */1 * * * *")
    public void recibirProgresoLogistica() {
        List<NotificacionLogisticaDTO> notificaciones;
        try {
            notificaciones = brokerLogistica.obtenerProgreso();
        } catch (LogisticaNoDisponibleException e) {
            System.out.println("[progreso-logistica] No se pudo obtener el progreso: " + e.getMessage());
            throw e;
        }

        for (NotificacionLogisticaDTO notificacion : notificaciones) {
            try {
                this.procesarNotificacion(notificacion);
            } catch (Exception e) {
                System.out.println("[progreso-logistica] No se pudo procesar la notificación " + notificacion.getTipoNotificacion() + ": " + e.getMessage());
            }
        }
    }

    public List<DireccionResponseDTO> getDepositos() {
        return donacionRepository.findDepositos().stream().map(mapper::toDTO).toList();
    }

    public Page<DonacionIndependienteDTO> buscarDonacionesDeEntidad(UUID entidadId, Pageable pageable) {
        return donacionIndependienteRepository
                .findByEntidadBeneficiaria(entidadId, pageable)
                .map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Page<DonacionIndependienteDTO> buscarDonacionesDeDonante(
            UUID donanteId, EstadoDeDonacion estado, Long categoriaId, Long subcategoriaId, Pageable pageable) {

        return donacionIndependienteRepository
                .buscarDeDonante(donanteId, estado, categoriaId, subcategoriaId, pageable)
                .map(mapper::toDTO);
    }
}
