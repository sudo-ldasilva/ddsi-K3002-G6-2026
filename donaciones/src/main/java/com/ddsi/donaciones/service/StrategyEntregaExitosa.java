package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Donacion.EstadoDonacion;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.dto.NotificacionLogisticaDTO;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

public class StrategyEntregaExitosa implements StrategyNotificacionLogistica {
    @Autowired
    GestorDonaciones gestorDonaciones;

    public void procesarNotificacionLogistica(NotificacionLogisticaDTO notificacionLogistica) {
        for(UUID uuid : notificacionLogistica.getDonacionesIndependientes()){
            DonacionIndependiente donacionInd = gestorDonaciones.obtenerDonacionIndependienteByUUID(uuid);

            donacionInd.cambiarEstado(new EstadoDonacion(EstadoDeDonacion.ENTREGADA, LocalDateTime.now()));
            NotificacionDispatcherService notif = new NotificacionDispatcherService();
            notif.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(), "Su donación fue entregada! Comprobante: " + notificacionLogistica.getCamion() + " " + notificacionLogistica.getFechaHora());
            ArrayList<Contacto> contactosEntidad = new ArrayList<>();
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "whatsapp"));
            contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), "sms"));
            notif.notificar(contactosEntidad, "Su donación fue entregada! Comprobante: " + notificacionLogistica.getCamion() + " " + notificacionLogistica.getFechaHora());
        }
    }
}
