package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.EstadoDonacion;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.CampaniaNecesidad;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.EntidadBeneficiaria;
import com.ddsi.donaciones.domain.EntidadBeneficiaria.NecesidadIndividual;
import com.ddsi.donaciones.dto.CampaniaNecesidadDTO;
import com.ddsi.donaciones.errors.NecesidadNotFoundException;
import com.ddsi.donaciones.errors.NecesidadYaCubiertaException;
import com.ddsi.donaciones.mapper.Mapper;
import com.ddsi.donaciones.repository.CampaniaNecesidadRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class GestorCampaniasNecesidad {
    private final Mapper mapper;
    private final CampaniaNecesidadRepository campaniaNecesidadRepository;
    private final GestorDonaciones gestorDonaciones;

    @Autowired
    public GestorCampaniasNecesidad(Mapper mapper, CampaniaNecesidadRepository campaniaNecesidadRepository, GestorDonaciones gestorDonaciones) {
        this.mapper = mapper;
        this.campaniaNecesidadRepository = campaniaNecesidadRepository;
        this.gestorDonaciones = gestorDonaciones;
    }

    public CampaniaNecesidadDTO getCampaniaNecesidadDTO(UUID id) {
        return mapper.toDTO(this.getCampaniaNecesidad(id));
    }

    public CampaniaNecesidad getCampaniaNecesidad(UUID id) {
        return campaniaNecesidadRepository.findById(id).orElseThrow(NecesidadNotFoundException::new);
    }

    public CampaniaNecesidadDTO eliminarCampania(UUID id) {
        CampaniaNecesidadDTO dto = mapper.toDTO(campaniaNecesidadRepository.findById(id).orElse(null));
        campaniaNecesidadRepository.deleteById(id);
        return dto;
    }

    @Transactional
    public void asignarDonacionIndependiente(UUID campaniaUUID, UUID donacionUUID) {
        DonacionIndependiente donacionIndependiente = gestorDonaciones.getDonacionIndependienteByUUID(donacionUUID);

        CampaniaNecesidad campania = this.getCampaniaNecesidad(campaniaUUID);
        EntidadBeneficiaria entidadBeneficiaria = campania.getEntidadBeneficiaria();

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
}
