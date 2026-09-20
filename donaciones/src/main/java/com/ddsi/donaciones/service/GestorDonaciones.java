package com.ddsi.donaciones.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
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
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.dto.BienDonadoDTO;
import com.ddsi.donaciones.dto.DonacionDTO;
import com.ddsi.donaciones.dto.DonacionIndependienteDTO;
import com.ddsi.donaciones.dto.DonacionesPorMailDTO;
import com.ddsi.donaciones.errors.DonacionIndependienteNotFoundException;
import com.ddsi.donaciones.errors.DonacionNotFoundException;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.errors.NecesidadYaCubiertaException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.DonacionIndependienteRepository;
import com.ddsi.donaciones.repository.DonacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class GestorDonaciones {
    private final DonacionRepository donacionRepository;
    private final DonacionIndependienteRepository donacionIndependienteRepository;

    private final Mapper mapper;
    private final GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;
    private final GestorDonantes gestorDonantes;

    @Autowired
    public GestorDonaciones(Mapper mapper, GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias, @Lazy GestorDonantes gestorDonantes, DonacionRepository donacionRepository, DonacionIndependienteRepository donacionIndependienteRepository) {
        this.donacionRepository = donacionRepository;
        this.donacionIndependienteRepository = donacionIndependienteRepository;
        this.mapper = mapper;
        this.gestorEntidadesBeneficiarias = gestorEntidadesBeneficiarias;
        this.gestorDonantes = gestorDonantes;
    }

    //POST
    public void donar(DonacionDTO dto) {
        Donacion donacion = new Donacion(dto.getDireccionDeposito(), mapper.toEntity(gestorDonantes.getDonante(dto.getDonante())),
                dto.getDescripcion(), dto.getBienes().stream().map(mapper::toEntity).collect(Collectors.toCollection(ArrayList::new)),
                dto.getFecha());
        donacionRepository.guardarDonacion(donacion);
    }

    //GET
    public ArrayList<DonacionDTO> getDonaciones() {
        return donacionRepository.getDonaciones().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    //PUT
    public DonacionDTO actualizarDonacion(UUID uuid ,DonacionDTO dto) {
        Donacion donacion = mapper.toEntity(this.getDonacionByUUID(uuid));

        ArrayList<BienDonado> bienesListitos = new ArrayList<>();
        for (BienDonadoDTO bien : dto.getBienes()) {
            bienesListitos.add(mapper.toEntity(bien));
        }

        donacion.setBienes(bienesListitos);
        donacion.setDeposito(dto.getDireccionDeposito());
        donacion.setDonante(mapper.toEntity(gestorDonantes.getDonante(dto.getDonante())));
        donacion.setDescripcion(dto.getDescripcion());
        donacion.setFueSegmentada(dto.yaFueSegmentada());
        donacionRepository.guardarDonacion(donacion);
        return dto;
    }

    //DELETE
    public DonacionDTO eliminarDonacionByUUID(UUID uuid) {
        return mapper.toDTO(donacionRepository.eliminarDonacion(uuid));
    }

    public ArrayList<DonacionIndependienteDTO> getDonacionesIndependientes() {
        return donacionIndependienteRepository.getDonacionesIndependientes().stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<DonacionesPorMailDTO> getDonacionesIndependientesPorMail() {
        ArrayList<DonacionIndependienteDTO> donaciones = this.getDonacionesIndependientes();

        Map<String, ArrayList<DonacionIndependienteDTO>> agrupadas = donaciones.stream()
                .collect(Collectors.groupingBy(
                        DonacionIndependienteDTO::getMailDonante,
                        Collectors.toCollection(ArrayList::new)
                ));

        ArrayList<DonacionesPorMailDTO> resultado = agrupadas.entrySet().stream()
                .map(entry -> new DonacionesPorMailDTO(entry.getKey(), entry.getValue()))
                .collect(Collectors.toCollection(ArrayList::new));

        return resultado;
    }

    public ArrayList<DonacionDTO> getDonacionesByDonante(Donante donante) {
        return donacionRepository.getDonacionesByDonante(donante.getMail()).stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public DonacionIndependienteDTO getDonacionIndependienteByUUID(UUID uuid) {
        DonacionIndependiente di = donacionIndependienteRepository.getDonacionIndependienteByUUID(uuid);
        if (di == null) throw new DonacionIndependienteNotFoundException();
        return mapper.toDTO(di);
    }

    public DonacionDTO getDonacionByUUID(UUID uuid) {
        Donacion donacion = donacionRepository.getDonacionByUUID(uuid);
        if (donacion == null) throw new DonacionNotFoundException();
        return mapper.toDTO(donacion);
    }

    public DonacionIndependienteDTO reemplazarComprobanteDonacion(UUID uuid ,ComprobanteRecepcion comprobanteRecepcion) {
        DonacionIndependiente donacion = mapper.toEntity(this.getDonacionIndependienteByUUID(uuid));
        donacion.setComprobante(comprobanteRecepcion);
        donacionIndependienteRepository.guardarDonacionIndependiente(donacion);
        return mapper.toDTO(donacion);
    }

    public ArrayList<DonacionIndependienteDTO> segmentarDonaciones() {
        ArrayList<DonacionIndependiente> donacionesCreadas = new ArrayList<>();
        donacionRepository.getDonaciones().stream().filter(d->!d.yaFueSegmentada()).forEach(d -> {
                ArrayList<DonacionIndependiente> dis = this.generarDonacionesIndependientes(d);
                donacionesCreadas.addAll(dis);
        });
        donacionesCreadas.forEach(donacionIndependienteRepository::guardarDonacionIndependiente);
        return donacionesCreadas.stream().map(mapper::toDTO).collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<DonacionIndependiente> generarDonacionesIndependientes(Donacion donacion) {
        ArrayList<DonacionIndependiente> donacionesInd = new ArrayList<>();

        for (BienDonado bien : donacion.getBienes()) {//para vencidos
            if (bien.getBien() instanceof BienPerecedero bienPerecedero) {
                if (bienPerecedero.estaVencido()) {
                    continue;
                }
            }
            Subcategoria sc = bien.getBien().getSubcategoria();

            DonacionIndependiente donacionInd =
                donacionesInd
                .stream()
                .filter(
                        d -> d.getSubcategoria().equals(sc)
                        && (
                            !sc.getCategoria().esPerecedero()
                            || !d.getSubcategoria().getCategoria().esPerecedero()
                            || ((BienPerecedero) d.getBienes().get(0).getBien()).getFechaVencimiento().equals(((BienPerecedero) bien.getBien()).getFechaVencimiento())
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

    //TODO revisar metodo cuando tengamos implementado un repository para las campañas
    public void asignarDonacionIndependiente(UUID donacionUUID, UUID campaniaUUID) {
        DonacionIndependiente donacionIndependiente = mapper.toEntity(this.getDonacionIndependienteByUUID(donacionUUID));

        EntidadBeneficiaria entidadBeneficiaria = mapper.toEntity(gestorEntidadesBeneficiarias.getEntidad(gestorEntidadesBeneficiarias.obtenerCampaniaDeNecesidad(campaniaUUID).getTelefonoEntidadBeneficiaria()));
        CampaniaNecesidad campania = entidadBeneficiaria.obtenerCampaniaNecesidad(campaniaUUID);

        //CampaniaNecesidad campania = mapper.toCampaniaNecesidad(gestorEntidadesBeneficiarias.obtenerCampaniaDeNecesidad(campaniaUUID));
        NecesidadIndividual necesidadAsignada = campania.getNecesidades().stream().filter(n -> n.getSubcategoria().equals(donacionIndependiente.getSubcategoria())).findFirst().orElse(null);
        if (necesidadAsignada == null) throw new NecesidadNotFoundException();
        if (necesidadAsignada.estaCubierta()) throw new NecesidadYaCubiertaException();

        //Asignacion
        necesidadAsignada.recibir(donacionIndependiente);
        donacionIndependiente.setNecesidad(necesidadAsignada);
        entidadBeneficiaria.sumarDonacionCuatrimestral();

        //Cambio de Estado
        donacionIndependiente.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ASIGNACION_REALIZADA, LocalDate.now()));

        //Guardo la entidad (incluye la campaña) y la donacion independiente
        gestorEntidadesBeneficiarias.reemplazarEntidadBeneficiaria(mapper.toDTO(entidadBeneficiaria));
        donacionIndependienteRepository.guardarDonacionIndependiente(donacionIndependiente);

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

    public void cambiarEstadoDonacionesVencidas() {
        donacionIndependienteRepository.getDonacionesIndependientes()
            .stream()
            .filter(d ->
                d.getEstadoActual().getEstado() == EstadoDeDonacion.EN_DEPOSITO
                && d.getSubcategoria().getCategoria().esPerecedero()
                && ((BienPerecedero) d.getBienes().get(0).getBien()).estaVencido()
            )
            .forEach(d -> {
                d.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.VENCIDA, LocalDate.now()));
                donacionIndependienteRepository.guardarDonacionIndependiente(d);
            });
    }

    //TODO Ver como se deberia integrar con logistica
    public void recibirAsignacionDeRuta(ArrayList<UUID> donacionesIndependienteUUID) {
        for (UUID uuid : donacionesIndependienteUUID) {
            DonacionIndependiente donacionInd = mapper.toEntity(getDonacionIndependienteByUUID(uuid));

            donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ASIGNACION_REALIZADA, LocalDate.now()));
            NotificacionDispatcherService notif = new NotificacionDispatcherService();
            notif.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(), "Su donación fue asignada!");
            ArrayList<Contacto> contactosEntidad = new ArrayList<>();
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "whatsapp"));
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "sms"));
            notif.notificar(contactosEntidad, "Su donación fue asignada!");
        };
    }

    public void recibirInicioDeRuta(ArrayList<UUID> donacionesIndependienteUUID, String enlaceMapa) {
        for (UUID uuid : donacionesIndependienteUUID) {
            DonacionIndependiente donacionInd = mapper.toEntity(getDonacionIndependienteByUUID(uuid));

            donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.EN_TRASLADO, LocalDate.now()));
            NotificacionDispatcherService notif = new NotificacionDispatcherService();
            notif.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(), "Su donación está en camino! Mapa: " + enlaceMapa);
            ArrayList<Contacto> contactosEntidad = new ArrayList<>();
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "whatsapp"));
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "sms"));
            notif.notificar(contactosEntidad, "Su donación está en camino! Mapa: " + enlaceMapa);
        };
    }

    public void recibirEntregaExitosa(UUID donacionIndependiente, ComprobanteRecepcion comprobante) {
        DonacionIndependiente donacionInd = mapper.toEntity(getDonacionIndependienteByUUID(donacionIndependiente));

        donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ENTREGADA, LocalDate.now()));
        NotificacionDispatcherService notif = new NotificacionDispatcherService();
        notif.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(), "Su donación fue entregada! Comprobante: " + comprobante.toString());
        ArrayList<Contacto> contactosEntidad = new ArrayList<>();
        contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "whatsapp"));
        contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "sms"));
        notif.notificar(contactosEntidad, "Su donación fue entregada! Comprobante: " + comprobante.toString());

    }

    public void recibirEntregaFallida(UUID donacionIndependiente, String justificacion, boolean puedeReasignarse) {
        DonacionIndependiente donacionInd = mapper.toEntity(getDonacionIndependienteByUUID(donacionIndependiente));

        donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ENTREGA_FALLIDA, LocalDate.now()));
        NotificacionDispatcherService notif = new NotificacionDispatcherService();
        notif.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(), "Su donación no se pudo entregar :( Justificación: " + justificacion);
        ArrayList<Contacto> contactosEntidad = new ArrayList<>();
        contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "whatsapp"));
        contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "sms"));
        notif.notificar(contactosEntidad, "Su donación no se pudo entregar :( Justificación: " + justificacion);
        // TODO Notificar al usuario Administrador también

        if (puedeReasignarse) {
            donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.EN_DEPOSITO, LocalDate.now()));
        }
    }

    public void dropDonaciones() {
        donacionRepository.drop();
        donacionIndependienteRepository.drop();
    }
}
