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
public class StrategyEntregaExitosa implements StrategyNotificacionLogistica {
    private final GestorDonaciones gestorDonaciones;
    private final NotificacionDispatcherService notificacionDispatcherService;

    @Autowired
    public StrategyEntregaExitosa(@Lazy GestorDonaciones gestorDonaciones, NotificacionDispatcherService notificacionDispatcherService) {
        this.gestorDonaciones = gestorDonaciones;
        this.notificacionDispatcherService = notificacionDispatcherService;
    }

    public void procesarNotificacionLogistica(NotificacionLogisticaDTO notificacionLogistica) {
        for(UUID uuid : notificacionLogistica.getDonacionesIndependientes()){
            DonacionIndependiente donacionInd = gestorDonaciones.getDonacionIndependienteByUUID(uuid);

            donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ENTREGADA, LocalDateTime.now()));
            notificacionDispatcherService.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(), "Su donación fue entregada! Comprobante: " + notificacionLogistica.getCamion() + " " + notificacionLogistica.getFechaHora());
            ArrayList<Contacto> contactosEntidad = new ArrayList<>();
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "whatsapp"));
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "sms"));
            notificacionDispatcherService.notificar(contactosEntidad, "Su donación fue entregada! Comprobante: " + notificacionLogistica.getCamion() + " " + notificacionLogistica.getFechaHora());
        }
    }
}
