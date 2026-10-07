package com.ddsi.donaciones.service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.*;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.broker.BrokerLogistica;
import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.errors.BienNotFoundException;
import com.ddsi.donaciones.errors.DonacionIndependienteNotFoundException;
import com.ddsi.donaciones.errors.DonacionNotFoundException;
import com.ddsi.donaciones.errors.UnprocessableEntityException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.BienRepository;
import com.ddsi.donaciones.repository.DonacionIndependienteRepository;
import com.ddsi.donaciones.repository.DonacionRepository;
import com.ddsi.donaciones.repository.SubcategoriaRepository;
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
    private final SubcategoriaRepository subcategoriaRepository;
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
                            SubcategoriaRepository subcategoriaRepository, BienRepository bienRepository, BrokerLogistica brokerLogistica, StrategyInicioRuta strategyInicioRuta,
                            StrategyEntregaExitosa strategyEntregaExitosa, StrategyEntregaFallida strategyEntregaFallida) {
        this.donacionRepository = donacionRepository;
        this.donacionIndependienteRepository = donacionIndependienteRepository;
        this.subcategoriaRepository = subcategoriaRepository;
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

        for(BienDonadoDTO bienDonadodto : dto.getBienes()){
            BienDTO bienDTO = bienDonadodto.getBien();
            Subcategoria sub = subcategoriaRepository.findByNombre(bienDonadodto.getBien().getSubcategoria()).orElseThrow(UnprocessableEntityException::new);
            Categoria cat = sub.getCategoria();
            if(cat.getEsPerecedero()){
                bienes.add(new BienDonado(bienDonadodto.getCantidad(), new BienPerecedero(bienDTO.getDescripcion(), bienDTO.getFoto(), sub,
                        bienDTO.getFechaVencimiento(), bienDTO.getPeso(), bienDTO.getVolumen())));
            } else if(cat.getEsUsable()) {
                bienes.add(new BienDonado(bienDonadodto.getCantidad(), new BienUsable(bienDTO.getDescripcion(), bienDTO.getFoto(), sub, bienDTO.getEsUsado(), bienDTO.getPeso(), bienDTO.getVolumen())));
            } else {
                bienes.add(new BienDonado(bienDonadodto.getCantidad(), bienRepository.findBienNormalByDescripcion(bienDTO.getDescripcion()).orElseThrow(BienNotFoundException::new)));
            }
        }


        Donacion donacion = new Donacion(mapper.toEntity(dto.getDireccionDeposito()), gestorDonantes.obtenerDonante(dto.getDonante()),
                dto.getDescripcion(), bienes, dto.getFecha());
        return mapper.toDTO(donacionRepository.save(donacion));
    }

    public List<DonacionDTO> getDonaciones() {
        return donacionRepository.findAll().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public Donacion getDonacionByUUID(UUID uuid) {
        return donacionRepository.findById(uuid).orElseThrow(DonacionNotFoundException::new);
    }

    public List<Donacion> getDonacionesByDonante(Donante donante) {
        // TODO Fix
        // return donacionRepository.findAllByDonante(donante.getMail());
        return null;
    }

    public DonacionDTO actualizarDonacion(UUID uuid ,DonacionDTO dto) {
        //TODO Arreglar
        /*
        Donacion donacion = this.getDonacionByUUID(uuid);

        ArrayList<BienDonado> bienesListitos = new ArrayList<>();
        for (BienDonadoDTO bien : dto.getBienes()) {
            bienesListitos.add(mapper.toEntity(bien));
        }

        donacion.setBienes(bienesListitos);
        donacion.setDireccionDeposito(mapper.toEntity(dto.getDireccionDeposito()));
        donacion.setDonante(gestorDonantes.obtenerDonante(dto.getDonante()));
        donacion.setDescripcion(dto.getDescripcion());
        donacion.setFueSegmentada(dto.yaFueSegmentada());
        */
        return dto;
    }

    public DonacionDTO eliminarDonacionByUUID(UUID uuid) {
        DonacionDTO d = mapper.toDTO(donacionRepository.findById(uuid).orElse(null));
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

    public DonacionIndependienteDTO reemplazarComprobanteDonacion(UUID uuid ,ComprobanteRecepcion comprobanteRecepcion) {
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
            if (bien.getBien() instanceof BienPerecedero bienPerecedero && bienPerecedero.estaVencido()) {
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
                            || ((BienPerecedero) d.getBienes().getFirst().getBien()).getFechaVencimiento().equals(((BienPerecedero) bien.getBien()).getFechaVencimiento())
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
    @Scheduled(cron="0 0 0 * * *")
    public List<DonacionIndependienteDTO> segmentarDonaciones() {
        ArrayList<DonacionIndependiente> donacionesCreadas = new ArrayList<>();
        // TODO SQL Magic needed here please
        donacionRepository.findAll().stream().filter(d->!d.getFueSegmentada()).forEach(d -> {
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
                && ((BienPerecedero) d.getBienes().getFirst().getBien()).estaVencido()
            )
            .forEach(d -> d.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.VENCIDA, LocalDateTime.now())));
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void enviarDonacionesAsignadas(){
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
    public void recibirNotificaciones(){
        ArrayList<NotificacionLogisticaDTO> notificaciones = restClient
                .get()
                .uri(this.notificacionesDireccionBase + "/notificaciones")
                .retrieve()
                .body(new ParameterizedTypeReference<>(){});

        if(notificaciones != null) notificaciones.forEach(this::procesarNotificacion);
    }

}
