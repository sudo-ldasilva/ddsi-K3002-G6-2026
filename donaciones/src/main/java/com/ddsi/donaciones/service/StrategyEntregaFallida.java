package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.EstadoDonacion;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import com.ddsi.donaciones.dto.NotificacionLogisticaDTO;

import jakarta.transaction.Transactional;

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
    @Transactional
    public void procesarNotificacionLogistica(NotificacionLogisticaDTO notificacionLogisticaDTO) {
        for(UUID uuid : notificacionLogisticaDTO.getDonacionesIndependientes()){
            gestorDonaciones.cambiarEstadoFallida(uuid, notificacionLogisticaDTO.getJustificacion());
            DonacionIndependiente donacionInd = gestorDonaciones.getDonacionIndependienteByUUID(uuid);

            avisarSinInterrumpir("la entrega fallida de " + uuid, () -> {
                notificacionDispatcherService.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(),
                        "Su donación no se pudo entregar Justificación: " + notificacionLogisticaDTO.getJustificacion(),
                        donacionInd.getDonacion().getDonante().getId());
                ArrayList<Contacto> contactosEntidad = new ArrayList<>();
                contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), TipoContacto.WHATSAPP));
                contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), TipoContacto.SMS));
                notificacionDispatcherService.notificar(contactosEntidad,
                        "Su donación no se pudo entregar Justificación: " + notificacionLogisticaDTO.getJustificacion(),
                        donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getUuid());
            });

            // Habría que notificar al usuario Administrador también?

            if (gestorDonaciones.puedeReasignarse(notificacionLogisticaDTO.getJustificacion())) {
                donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.EN_DEPOSITO, LocalDateTime.now()));
                donacionInd.setNecesidad(null);
            }
        }
    }
}
