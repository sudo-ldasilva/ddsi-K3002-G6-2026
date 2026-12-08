package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Donacion.DonacionIndependiente;
import com.ddsi.donaciones.domain.Donacion.EstadoDeDonacion;
import com.ddsi.donaciones.domain.Locacion.Contacto;
import com.ddsi.donaciones.domain.Locacion.TipoContacto;
import com.ddsi.donaciones.dto.NotificacionLogisticaDTO;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.UUID;

@Service
public class StrategyInicioRuta implements StrategyNotificacionLogistica {

    private final GestorDonaciones gestorDonaciones;
    private final NotificacionDispatcherService notificacionDispatcherService;

    @Autowired
    public StrategyInicioRuta(@Lazy GestorDonaciones gestorDonaciones, NotificacionDispatcherService notificacionDispatcherService) {
        this.gestorDonaciones = gestorDonaciones;
        this.notificacionDispatcherService = notificacionDispatcherService;
    }

    @Override
    @Transactional
    public void procesarNotificacionLogistica(NotificacionLogisticaDTO notificacionLogisticaDTO) {
        for (UUID uuid : notificacionLogisticaDTO.getDonacionesIndependientes()) {
            gestorDonaciones.cambiarEstado(uuid, EstadoDeDonacion.EN_TRASLADO);
            DonacionIndependiente donacionInd = gestorDonaciones.getDonacionIndependienteByUUID(uuid);

            avisarSinInterrumpir("el inicio de ruta de " + uuid, () -> {
                notificacionDispatcherService.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(),
                        "Su donación está en camino! Mapa: " + notificacionLogisticaDTO.getMapa(),
                        donacionInd.getDonacion().getDonante().getId());
                ArrayList<Contacto> contactosEntidad = new ArrayList<>();
                contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), TipoContacto.WHATSAPP));
                contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), TipoContacto.SMS));
                notificacionDispatcherService.notificar(contactosEntidad,
                        "Su donación está en camino! Mapa: " + notificacionLogisticaDTO.getMapa(),
                        donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getUuid());
            });
        }
    }
}
