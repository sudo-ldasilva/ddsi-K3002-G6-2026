package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.EstadoDonacion;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.dto.NotificacionLogisticaDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

@Service
public class StrategyEntregaFallida implements StrategyNotificacionLogistica{

    private final GestorDonaciones gestorDonaciones;
    private final NotificacionDispatcherService notificacionDispatcherService;

    @Autowired
    public StrategyEntregaFallida(@Lazy GestorDonaciones gestorDonaciones, NotificacionDispatcherService notificacionDispatcherService) {
        this.gestorDonaciones = gestorDonaciones;
        this.notificacionDispatcherService = notificacionDispatcherService;
    }

    @Override
    public void procesarNotificacionLogistica(NotificacionLogisticaDTO notificacionLogisticaDTO) {
        for(UUID uuid : notificacionLogisticaDTO.getDonacionesIndependientes()){
            DonacionIndependiente donacionInd = gestorDonaciones.getDonacionIndependienteByUUID(uuid);

            donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ENTREGA_FALLIDA, LocalDateTime.now()));
            notificacionDispatcherService.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(), "Su donación no se pudo entregar :( Justificación: " + notificacionLogisticaDTO.getJustificacion());
            ArrayList<Contacto> contactosEntidad = new ArrayList<>();
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "whatsapp"));
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "sms"));
            notificacionDispatcherService.notificar(contactosEntidad, "Su donación no se pudo entregar :( Justificación: " + notificacionLogisticaDTO.getJustificacion());
            // TODO Notificar al usuario Administrador también

            if (gestorDonaciones.puedeReasignarse(notificacionLogisticaDTO.getJustificacion())) {
                donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.EN_DEPOSITO, LocalDateTime.now()));
            }
        }
    }
}
