package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.EstadoDonacion;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadIndividual;
import com.ddsi.donaciones.dto.CampaniaNecesidadResponseDTO;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.errors.NecesidadYaCubiertaException;
import com.ddsi.donaciones.errors.AsignacionDeDonacionIndependienteInvalidaException;
import com.ddsi.donaciones.errors.EntidadBeneficiariaNotFoundException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class GestorCampaniasNecesidad {
    private final Mapper mapper;
    private final CampaniaNecesidadRepository campaniaNecesidadRepository;
    private final GestorDonaciones gestorDonaciones;

    // @Autowired
    // private NotificacionDispatcherService notificacionDispatcherService;

    public GestorCampaniasNecesidad(Mapper mapper, CampaniaNecesidadRepository campaniaNecesidadRepository, GestorDonaciones gestorDonaciones) {
        this.mapper = mapper;
        this.campaniaNecesidadRepository = campaniaNecesidadRepository;
        this.gestorDonaciones = gestorDonaciones;
    }

    public CampaniaNecesidadResponseDTO getCampaniaNecesidadDTO(UUID id) {
        return mapper.toDTO(this.getCampaniaNecesidad(id));
    }

    public CampaniaNecesidad getCampaniaNecesidad(UUID id) {
        return campaniaNecesidadRepository.findById(id).orElseThrow(NecesidadNotFoundException::new);
    }

    public CampaniaNecesidadResponseDTO eliminarCampania(UUID id) {
        CampaniaNecesidad cn = campaniaNecesidadRepository.findById(id).orElseThrow(NecesidadNotFoundException::new);
        cn.setActivo(false);
        return mapper.toDTO(campaniaNecesidadRepository.save(cn));
    }

    @Transactional
    public void asignarDonacionIndependiente(UUID campaniaUUID, UUID donacionUUID) {
        DonacionIndependiente donacionIndependiente = gestorDonaciones.getDonacionIndependienteByUUID(donacionUUID);
        if (!donacionIndependiente.getEstadoActual().getEstado().equals(EstadoDeDonacion.EN_DEPOSITO)) throw new AsignacionDeDonacionIndependienteInvalidaException();

        CampaniaNecesidad campania = this.getCampaniaNecesidad(campaniaUUID);
        EntidadBeneficiaria entidadBeneficiaria = campania.getEntidadBeneficiaria();
        if (!entidadBeneficiaria.getActivo()) throw new EntidadBeneficiariaNotFoundException();

        NecesidadIndividual necesidadAsignada = campania.getNecesidades().stream().filter(n -> n.getSubcategoria().getId().equals(donacionIndependiente.getSubcategoria().getId())).findFirst().orElse(null);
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
        // ArrayList<Contacto> contactosDonante = new ArrayList<>(donacionIndependiente.getDonacion().getDonante().getMediosDeContacto());
        // notificacionDispatcherService.notificar(contactosDonante,
        //         String.format("Asignacion de Donacion: Se asigno el bien %s a la entidad %s", donacionIndependiente.getSubcategoria(), campania.getEntidadBeneficiaria().getRazonSocial()));
        // ArrayList<Contacto> contactoEntidad = new ArrayList<>();
        // contactoEntidad.add(new Contacto(campania.getEntidadBeneficiaria().getTelefono(), "whatsapp"));
        // contactoEntidad.add(new Contacto(campania.getEntidadBeneficiaria().getTelefono(), "sms"));
        // notificacionDispatcherService.notificar(contactoEntidad, String.format("Asignacion de Donacion: Se te asigno el bien %s", donacionIndependiente.getSubcategoria()));
    }
}
