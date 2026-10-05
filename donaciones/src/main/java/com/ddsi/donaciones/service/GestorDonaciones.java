package com.ddsi.donaciones.service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import com.ddsi.donaciones.domain.Donacion.Donacion;
import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.BienDonado;
import com.ddsi.donaciones.domain.Donacion.Subcategoria;
import com.ddsi.donaciones.domain.Donacion.BienPerecedero;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadIndividual;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.EstadoDonacion;
import com.ddsi.donaciones.domain.Donacion.ComprobanteRecepcion;
import com.ddsi.donaciones.domain.Donante.Donante;
import com.ddsi.donaciones.dto.*;
import com.ddsi.donaciones.errors.DonacionIndependienteNotFoundException;
import com.ddsi.donaciones.errors.DonacionNotFoundException;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.errors.NecesidadYaCubiertaException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.DonacionIndependienteRepository;
import com.ddsi.donaciones.repository.DonacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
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
    private final RestClient restClient;
    private static final String URL_ENVIO_DONACIONES_LOGISTICA = "http://localhost:8083/rutas";
    private static final String URL_RECIBIR_NOTIFICACIONES = "http://localhost:8083/notificaciones";
    private final Mapper mapper;
    private final GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;
    private final GestorDonantes gestorDonantes;
    private final Map<TipoNotificacion, StrategyNotificacionLogistica> strategies;

    @Autowired
    public GestorDonaciones(Mapper mapper, GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias, @Lazy GestorDonantes gestorDonantes, DonacionRepository donacionRepository, DonacionIndependienteRepository donacionIndependienteRepository) {
        this.donacionRepository = donacionRepository;
        this.donacionIndependienteRepository = donacionIndependienteRepository;
        this.mapper = mapper;
        this.gestorEntidadesBeneficiarias = gestorEntidadesBeneficiarias;
        this.gestorDonantes = gestorDonantes;
        this.restClient = RestClient.builder().build();
        this.strategies = new HashMap<>();

        this.strategies.put(TipoNotificacion.INICIO_RUTA, new StrategyInicioRuta());
        this.strategies.put(TipoNotificacion.ENTREGA_EXITOSA, new StrategyEntregaExitosa());
        this.strategies.put(TipoNotificacion.ENTREGA_FALLIDA, new StrategyEntregaFallida());
    }

    //POST
    public DonacionDTO donar(DonacionDTO dto) {
        Donacion donacion = new Donacion(mapper.toEntity(dto.getDireccionDeposito()), gestorDonantes.obtenerDonante(dto.getDonante()),
                dto.getDescripcion(), dto.getBienes().stream().map(mapper::toEntity).collect(Collectors.toCollection(ArrayList::new)),
                dto.getFecha());
        donacionRepository.save(donacion);
        return mapper.toDTO(donacion);
    }

    //GET
    public List<DonacionDTO> getDonaciones() {
        return donacionRepository.findAll().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    //PUT
    public DonacionDTO actualizarDonacion(UUID uuid ,DonacionDTO dto) {
        Donacion donacion = this.obtenerDonacionByUUID(uuid);

        ArrayList<BienDonado> bienesListitos = new ArrayList<>();
        for (BienDonadoDTO bien : dto.getBienes()) {
            bienesListitos.add(mapper.toEntity(bien));
        }

        donacion.setBienes(bienesListitos);
        donacion.setDireccionDeposito(mapper.toEntity(dto.getDireccionDeposito()));
        donacion.setDonante(gestorDonantes.obtenerDonante(dto.getDonante()));
        donacion.setDescripcion(dto.getDescripcion());
        donacion.setFueSegmentada(dto.yaFueSegmentada());
        return dto;
    }

    //DELETE
    public DonacionDTO eliminarDonacionByUUID(UUID uuid) {
        DonacionDTO d = mapper.toDTO(donacionRepository.findById(uuid).orElse(null));
        donacionRepository.deleteById(uuid);
        return d;
    }

    public List<DonacionIndependienteDTO> getDonacionesIndependientes() {
        return donacionIndependienteRepository.findAll().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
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

    public List<Donacion> getDonacionesByDonante(Donante donante) {
        // TODO Fix
        // return donacionRepository.findAllByDonante(donante.getMail());
        return null;
    }

    public DonacionIndependienteDTO getDonacionIndependienteByUUID(UUID uuid) {
        return mapper.toDTO(this.obtenerDonacionIndependienteByUUID(uuid));
    }

    public DonacionIndependiente obtenerDonacionIndependienteByUUID(UUID uuid) {
        return donacionIndependienteRepository.findById(uuid).orElseThrow(DonacionIndependienteNotFoundException::new);
    }

    public Donacion obtenerDonacionByUUID(UUID uuid) {
        return donacionRepository.findById(uuid).orElseThrow(DonacionNotFoundException::new);
    }

    public DonacionIndependienteDTO reemplazarComprobanteDonacion(UUID uuid ,ComprobanteRecepcion comprobanteRecepcion) {
        DonacionIndependiente donacion = this.obtenerDonacionIndependienteByUUID(uuid);
        donacion.setComprobante(comprobanteRecepcion);
        return mapper.toDTO(donacion);
    }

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

    public void asignarDonacionIndependiente(UUID donacionUUID, UUID campaniaUUID) {
        DonacionIndependiente donacionIndependiente = this.obtenerDonacionIndependienteByUUID(donacionUUID);

        EntidadBeneficiaria entidadBeneficiaria = gestorEntidadesBeneficiarias.obtenerEntidad(gestorEntidadesBeneficiarias.obtenerCampaniaDeNecesidad(campaniaUUID).getTelefonoEntidadBeneficiaria());
        CampaniaNecesidad campania = entidadBeneficiaria.obtenerCampaniaNecesidad(campaniaUUID);

        NecesidadIndividual necesidadAsignada = campania.getNecesidades().stream().filter(n -> n.getSubcategoria().getNombre().equals(donacionIndependiente.getSubcategoria().getNombre())).findFirst().orElse(null);
        if (necesidadAsignada == null){
            throw new NecesidadNotFoundException();
        }
        if (necesidadAsignada.estaCubierta()) throw new NecesidadYaCubiertaException();

        //Asignacion
        necesidadAsignada.recibir(donacionIndependiente);
        donacionIndependiente.setNecesidad(necesidadAsignada);
        entidadBeneficiaria.sumarDonacionCuatrimestral();

        //Cambio de Estado
        donacionIndependiente.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ASIGNACION_REALIZADA, LocalDateTime.now()));


        //Envio de notificaciones
        // NotificacionDispatcherService notificacionDispatcherService = new NotificacionDispatcherService();
        // ArrayList<Contacto> contactosDonante = new ArrayList<>(donacionIndependiente.getDonacion().getDonante().getMediosDeContacto());
        // notificacionDispatcherService.notificar(contactosDonante,
        //         String.format("Asignacion de Donacion: Se asigno el bien %s a la entidad %s", donacionIndependiente.getSubcategoria(), campania.getEntidadBeneficiaria().getRazonSocial()));
        // ArrayList<Contacto> contactoEntidad = new ArrayList<>();
        // contactoEntidad.add(new Contacto(campania.getEntidadBeneficiaria().getTelefono(), "whatsapp"));
        // contactoEntidad.add(new Contacto(campania.getEntidadBeneficiaria().getTelefono(), "sms"));
        // notificacionDispatcherService.notificar(contactoEntidad, String.format("Asignacion de Donacion: Se te asigno el bien %s", donacionIndependiente.getSubcategoria()));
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

    public DonacionIndependienteDTO cambiarEstado(UUID uuid, EstadoDeDonacion estado) {
        DonacionIndependiente donacion = this.obtenerDonacionIndependienteByUUID(uuid);
        donacion.cambiarEstado(new EstadoDonacion(estado, LocalDateTime.now()));
        return mapper.toDTO(donacion);
    }

    public boolean puedeReasignarse(String justificacion) {
        return !justificacion.contentEquals("vencida");
    }

    public void procesarNotificacion(NotificacionLogisticaDTO notificacion) {
        strategies.get(notificacion.getTipoNotificacion()).procesarNotificacionLogistica(notificacion);
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void enviarDonacionesAsignadas(){
        // TODO SQL Magic right here please
        ArrayList<DonacionIndependiente> donacionesAsignadas = donacionIndependienteRepository.findAll().stream().filter(d -> d.getEstadoActual().getEstado().equals(EstadoDeDonacion.ASIGNACION_REALIZADA)).collect(Collectors.toCollection(ArrayList::new));

        ArrayList<DonacionIndependienteLogisticaDTO> request = donacionesAsignadas.stream().map(d -> new DonacionIndependienteLogisticaDTO(
                d.getUUID(), d.pesoTotal(), d.volumenTotal(), d.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(),
                d.getNecesidad().getCampania().getEntidadBeneficiaria().getRazonSocial(), d.getNecesidad().getCampania().getEntidadBeneficiaria().getDireccion(),
                d.getDonacion().getDireccionDeposito()
        )).collect(Collectors.toCollection(ArrayList::new));

        restClient
                .post()
                .uri(URL_ENVIO_DONACIONES_LOGISTICA)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();

        donacionesAsignadas.forEach(d -> d.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.LISTA_PARA_ENTREGAR, LocalDateTime.now())));
    }

    //TODO descomentar cuando se levante logistica
    //@Scheduled(cron = "0 */1 * * * *")
    public void recibirNotificaciones(){
        ArrayList<NotificacionLogisticaDTO> notificaciones = restClient
                .get()
                .uri(URL_RECIBIR_NOTIFICACIONES)
                .retrieve()
                .body(new ParameterizedTypeReference<>(){});

        if(notificaciones != null) notificaciones.forEach(this::procesarNotificacion);
    }

    public void dropDonaciones() {
        donacionRepository.deleteAll();
        donacionIndependienteRepository.deleteAll();
    }
}
