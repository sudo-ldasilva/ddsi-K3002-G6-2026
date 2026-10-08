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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class GestorDonaciones {
    private final DonacionRepository donacionRepository;
    private final DonacionIndependienteRepository donacionIndependienteRepository;
    private final BienRepository bienRepository;
    private final RestClient restClient;
    private final Mapper mapper;
    private final GestorDonantes gestorDonantes;
    private final BrokerLogistica brokerLogistica;
    private final Map<TipoNotificacion, StrategyNotificacionLogistica> strategies;
    @Value("${servicios.logistica.direccion}")
    private String logisticaDireccionBase;
    @Value("${servicios.notificaciones.direccion}")
    private String notificacionesDireccionBase;


    @Autowired
    public GestorDonaciones(Mapper mapper, @Lazy GestorDonantes gestorDonantes, DonacionRepository donacionRepository, DonacionIndependienteRepository donacionIndependienteRepository,
                            BienRepository bienRepository, BrokerLogistica brokerLogistica, StrategyInicioRuta strategyInicioRuta, StrategyEntregaExitosa strategyEntregaExitosa,
                            StrategyEntregaFallida strategyEntregaFallida) {
        this.donacionRepository = donacionRepository;
        this.donacionIndependienteRepository = donacionIndependienteRepository;
        this.bienRepository = bienRepository;
        this.mapper = mapper;
        this.gestorDonantes = gestorDonantes;
        this.brokerLogistica = brokerLogistica;
        this.strategies = Map.of(TipoNotificacion.INICIO_RUTA, strategyInicioRuta, TipoNotificacion.ENTREGA_EXITOSA, strategyEntregaExitosa, TipoNotificacion.ENTREGA_FALLIDA, strategyEntregaFallida);
        this.restClient = RestClient.builder().build();
    }

    //CRUD Donacion
    public DonacionDTO donar(DonacionDTO dto) {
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

        Donacion donacion = new Donacion(mapper.toEntity(dto.getDireccionDeposito()), gestorDonantes.obtenerDonante(dto.getDonante()),
                dto.getDescripcion(), bienes, LocalDate.now());
        return mapper.toDTO(donacionRepository.save(donacion));
    }

    public List<DonacionDTO> getDonaciones() {
        return donacionRepository.findAll().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public Donacion getDonacionByUUID(UUID uuid) {
        return donacionRepository.findById(uuid).orElseThrow(DonacionNotFoundException::new);
    }

    public List<Donacion> getDonacionesByDonante(Donante donante) {
        return donacionRepository.findByDonante(donante);
    }

    public DonacionDTO actualizarDonacion(UUID uuid, DonacionDTO dto) {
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
        donacion.setDireccionDeposito(mapper.toEntity(dto.getDireccionDeposito()));
        donacion.setDonante(gestorDonantes.obtenerDonante(dto.getDonante()));
        donacion.setDescripcion(dto.getDescripcion());
        return mapper.toDTO(donacionRepository.save(donacion));
    }

    public DonacionDTO eliminarDonacionByUUID(UUID uuid) {
        DonacionDTO d = mapper.toDTO(donacionRepository.findById(uuid).orElse(null));
        if (d.yaFueSegmentada()) throw new DonacionYaSegmentadaException();
        donacionRepository.deleteById(uuid);
        return d;
    }

    //GET/PUT Donacion Independiente
    public List<DonacionIndependienteDTO> getDonacionesIndependientes() {
        return donacionIndependienteRepository.findAll().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public DonacionIndependienteDTO getDonacionIndependienteByUUIDDTO(UUID uuid) {
        return mapper.toDTO(this.getDonacionIndependienteByUUID(uuid));
    }

    public DonacionIndependiente getDonacionIndependienteByUUID(UUID uuid) {
        return donacionIndependienteRepository.findById(uuid).orElseThrow(DonacionIndependienteNotFoundException::new);
    }

    public List<DonacionesPorMailDTO> getDonacionesIndependientesPorMail() {
        List<DonacionIndependienteDTO> donaciones = this.getDonacionesIndependientes();

        Map<String, ArrayList<DonacionIndependienteDTO>> agrupadas = donaciones.stream()
                .collect(Collectors.groupingBy(
                        DonacionIndependienteDTO::getMailDonante,
                        Collectors.toCollection(ArrayList::new)
                ));

        return agrupadas.entrySet().stream()
                .map(entry -> new DonacionesPorMailDTO(entry.getKey(), entry.getValue()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public DonacionIndependienteDTO reemplazarComprobanteDonacion(UUID uuid, ComprobanteRecepcion comprobanteRecepcion) {
        DonacionIndependiente donacion = this.getDonacionIndependienteByUUID(uuid);
        donacion.setComprobante(comprobanteRecepcion);
        return mapper.toDTO(donacion);
    }

    public DonacionIndependienteDTO cambiarEstado(UUID uuid, EstadoDeDonacion estado) {
        DonacionIndependiente donacion = this.getDonacionIndependienteByUUID(uuid);
        donacion.cambiarEstado(new EstadoDonacion(estado, LocalDateTime.now()));
        return mapper.toDTO(donacion);
    }

    //OTROS

    public boolean puedeReasignarse(String justificacion) {
        return !justificacion.contentEquals("vencida");
    }

    public void procesarNotificacion(NotificacionLogisticaDTO notificacion) {
        strategies.get(notificacion.getTipoNotificacion()).procesarNotificacionLogistica(notificacion);
    }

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
                                    d -> d.getSubcategoria().equals(sc)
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

        return donacionesInd;
    }

    //SCHEDULERS
    @Scheduled(cron = "0 0 0 * * *")
    public List<DonacionIndependienteDTO> segmentarDonaciones() {
        ArrayList<DonacionIndependiente> donacionesCreadas = new ArrayList<>();
        // TODO SQL Magic needed here please
        donacionRepository.findAll().stream().filter(d -> !d.getFueSegmentada()).forEach(d -> {
            List<DonacionIndependiente> dis = this.generarDonacionesIndependientes(d);
            donacionesCreadas.addAll(dis);
        });
        donacionesCreadas.forEach(donacionIndependienteRepository::save);
        return donacionesCreadas.stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void cambiarEstadoDonacionesVencidas() {
        // TODO Ayuda SQL
        donacionIndependienteRepository.findAll()
                .stream()
                .filter(d ->
                        d.getEstadoActual().getEstado() == EstadoDeDonacion.EN_DEPOSITO
                                && d.getSubcategoria().getCategoria().getEsPerecedero()
                                && ((BienDonadoPerecedero) d.getBienes().getFirst()).estaVencido()
                )
                .forEach(d -> d.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.VENCIDA, LocalDateTime.now())));
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void enviarDonacionesAsignadas() {
        // TODO SQL Magic right here please
        ArrayList<DonacionIndependiente> donacionesAsignadas = donacionIndependienteRepository.findAll().stream().filter(d -> d.getEstadoActual().getEstado().equals(EstadoDeDonacion.ASIGNACION_REALIZADA)).collect(Collectors.toCollection(ArrayList::new));

        if (donacionesAsignadas.isEmpty()) return;

        ArrayList<DonacionIndependienteLogisticaDTO> request = donacionesAsignadas.stream().map(d -> new DonacionIndependienteLogisticaDTO(
                d.getUUID(), d.pesoTotal(), d.volumenTotal(), d.getNecesidad().getCampania().getEntidadBeneficiaria().getUuid().toString(),
                d.getNecesidad().getCampania().getEntidadBeneficiaria().getRazonSocial(), d.getNecesidad().getCampania().getEntidadBeneficiaria().getDireccion(),
                d.getDonacion().getDireccionDeposito()
        )).collect(Collectors.toCollection(ArrayList::new));

        restClient
                .post()
                .uri(this.logisticaDireccionBase + "/rutas")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();

        brokerLogistica.enviarSolicitudDeRutas(request);

        donacionesAsignadas.forEach(d -> d.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.LISTA_PARA_ENTREGAR, LocalDateTime.now())));
    }

    //TODO descomentar cuando se levante logistica
    //@Scheduled(cron = "0 */1 * * * *")
    public void recibirNotificaciones() {
        ArrayList<NotificacionLogisticaDTO> notificaciones = restClient
                .get()
                .uri(this.notificacionesDireccionBase + "/notificaciones")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });

        if (notificaciones != null) notificaciones.forEach(this::procesarNotificacion);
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
            }
        }
    }
}