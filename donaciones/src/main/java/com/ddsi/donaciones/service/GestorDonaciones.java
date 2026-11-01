package com.ddsi.donaciones.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.*;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.broker.BrokerLogistica;
import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.errors.*;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.BienRepository;
import com.ddsi.donaciones.repository.DonacionIndependienteRepository;
import com.ddsi.donaciones.repository.DonacionRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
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
                bienes.add(new BienDonadoPerecedero(bienDonadodto.getCantidad(), bien, bienDonadodto.getFechaVencimiento()));
            } else if (cat.getEsUsable()) {
                bienes.add(new BienDonadoUsable(bienDonadodto.getCantidad(), bien, bienDonadodto.getEsUsado()));
            } else {
                bienes.add(new BienDonado(bienDonadodto.getCantidad(), bien));
            }
        }

        Donacion donacion = new Donacion(
            gestorDirecciones.registrarDireccion(dto.getDireccionDeposito()),
            gestorDonantes.obtenerDonante(dto.getDonante()),
            dto.getDescripcion(),
            bienes,
            LocalDate.now()
        );
        return mapper.toDTO(donacionRepository.save(donacion));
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
                bienesListitos.add(new BienDonadoPerecedero(bienDonadodto.getCantidad(), bien, bienDonadodto.getFechaVencimiento()));
            } else if (cat.getEsUsable()) {
                bienesListitos.add(new BienDonadoUsable(bienDonadodto.getCantidad(), bien, bienDonadodto.getEsUsado()));
            } else {
                bienesListitos.add(new BienDonado(bienDonadodto.getCantidad(), bien));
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
        DonacionResponseDTO d = mapper.toDTO(donacionRepository.findById(uuid).orElse(null));
        if (d.yaFueSegmentada()) throw new DonacionYaSegmentadaException();
        donacionRepository.deleteById(uuid);
        return d;
    }

    //GET/PUT Donacion Independiente
    public List<DonacionIndependienteDTO> getDonacionesIndependientes(Boolean asignadas) {
        return donacionIndependienteRepository.findByAsignada(asignadas).stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public DonacionIndependienteDTO getDonacionIndependienteByUUIDDTO(UUID uuid) {
        return mapper.toDTO(this.getDonacionIndependienteByUUID(uuid));
    }

    public DonacionIndependiente getDonacionIndependienteByUUID(UUID uuid) {
        System.out.println("UUID Donacion: " + uuid);
        return donacionIndependienteRepository.findById(uuid).orElseThrow(DonacionIndependienteNotFoundException::new);
    }

    //TODO Revisar como se integra con la segmentacion de las donaciones
    /*
    public DonacionesPorUUIDDTO getDonacionesIndependientesPorUUID(String mail) {
        List<DonacionIndependienteDTO> donaciones = this.getDonacionesIndependientes();

        ArrayList<DonacionIndependienteDTO> donacionesFiltradas = donaciones.stream()
                .filter(d -> mail.equals(d.getUUIDDonante()))
                .collect(Collectors.toCollection(ArrayList::new));

        return new DonacionesPorUUIDDTO(mail, donacionesFiltradas);
    }
    */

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

    //OTROS
    public boolean puedeReasignarse(String justificacion) {
        return !justificacion.contentEquals("vencida");
    }

    public void procesarNotificacion(NotificacionLogisticaDTO notificacion) {
        StrategyNotificacionLogistica st = strategies.get(TipoNotificacion.valueOf(notificacion.getTipoNotificacion()));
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
        DonacionesPorUUIDDTO donacionesPorUUID = new DonacionesPorUUIDDTO(
            donacion.getDonante().getId(),
            donacionesInd.stream().map(d -> mapper.toDTOIncentivos(d)).toList()
        );
        incentivosService.enviarDonaciones(donacionesPorUUID);

        return donacionesInd;
    }

    //SCHEDULERS
    @Scheduled(cron="0 0 0 * * *")
    public List<DonacionIndependiente> segmentarDonaciones() {
        List<Donacion> donaciones = donacionRepository.findByFueSegmentada(false);
        return donaciones.stream().flatMap(d -> this.generarDonacionesIndependientes(d).stream()).toList();
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void cambiarEstadoDonacionesVencidas() {
        ArrayList<DonacionIndependiente> donacionesVencidas = new ArrayList<>(donacionIndependienteRepository.findDonacionesIndependientesVencidadEnDeposito());
        donacionesVencidas.forEach(d -> {
            d.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.VENCIDA, LocalDateTime.now()));
            donacionIndependienteRepository.save(d);
        });
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void enviarDonacionesAsignadas(){
        ArrayList<DonacionIndependiente> donacionesAsignadas = new ArrayList<>(donacionIndependienteRepository.findDonacionesEnEstadoAsignada());

        if (donacionesAsignadas.isEmpty()) return;

        ArrayList<DonacionIndependienteLogisticaDTO> request = donacionesAsignadas.stream().map(d -> new DonacionIndependienteLogisticaDTO(
            d.getUUID(),
            d.pesoTotal(),
            d.volumenTotal(),
            d.getNecesidad().getCampania().getEntidadBeneficiaria().getUuid().toString(),
            d.getNecesidad().getCampania().getEntidadBeneficiaria().getRazonSocial(),
            new DireccionLogisticaDTO(
                d.getNecesidad().getCampania().getEntidadBeneficiaria().getDireccion().getUUID(),
                d.getNecesidad().getCampania().getEntidadBeneficiaria().getDireccion().getCallePrincipal() + " " + d.getNecesidad().getCampania().getEntidadBeneficiaria().getDireccion().getAltura(),
                d.getNecesidad().getCampania().getEntidadBeneficiaria().getDireccion().getCiudad().getNombre(),
                d.getNecesidad().getCampania().getEntidadBeneficiaria().getDireccion().getCiudad().getProvincia().getPais().getNombre()
            ),
            new DireccionLogisticaDTO(
                d.getDonacion().getDireccionDeposito().getUUID(),
                d.getDonacion().getDireccionDeposito().getCallePrincipal() + " " + d.getDonacion().getDireccionDeposito().getAltura(),
                d.getDonacion().getDireccionDeposito().getCiudad().getNombre(),
                d.getDonacion().getDireccionDeposito().getCiudad().getProvincia().getPais().getNombre()
            )
        )).collect(Collectors.toCollection(ArrayList::new));
        System.out.println("----------------- Manda: " + request.size() + " donaciones a calcular ruta");

        // restClient
        //         .post()
        //         .uri(this.logisticaDireccionBase + "/rutas")
        //         .contentType(MediaType.APPLICATION_JSON)
        //         .body(request)
        //         .retrieve()
        //         .toBodilessEntity();

        brokerLogistica.enviarSolicitudDeRutas(request);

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
            return;
        }

        for (NotificacionLogisticaDTO notificacion : notificaciones) {
            try {
                this.procesarNotificacion(notificacion);
            } catch (Exception e) {
                System.out.println("[progreso-logistica] No se pudo procesar la notificación " + notificacion.getTipoNotificacion() + ": " + e.getMessage());
                throw e;
            }
        }
    }
}
