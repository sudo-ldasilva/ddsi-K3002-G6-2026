package com.ddsi.donaciones.service;

import com.ddsi.donaciones.domain.Donacion.ComprobanteRecepcion;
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
public class StrategyEntregaExitosa implements StrategyNotificacionLogistica {
    private final GestorDonaciones gestorDonaciones;
    private final NotificacionDispatcherService notificacionDispatcherService;
    private final IncentivosService incentivosService;

    @Autowired
    public StrategyEntregaExitosa(@Lazy GestorDonaciones gestorDonaciones, NotificacionDispatcherService notificacionDispatcherService, IncentivosService incentivosService) {
        this.gestorDonaciones = gestorDonaciones;
        this.notificacionDispatcherService = notificacionDispatcherService;
        this.incentivosService = incentivosService;
    }

    @Override
    @Transactional
    public void procesarNotificacionLogistica(NotificacionLogisticaDTO notificacionLogistica) {
        for(UUID uuid : notificacionLogistica.getDonacionesIndependientes()){
            gestorDonaciones.cambiarEstado(uuid, EstadoDeDonacion.ENTREGADA);
            //logistica es un pasamanos y el comprobante de entrega (con la fecha, camion y fotos) se crea aca
            gestorDonaciones.reemplazarComprobanteDonacion(uuid, new ComprobanteRecepcion(
                    notificacionLogistica.getFechaHora(),
                    notificacionLogistica.getCamion(),
                    notificacionLogistica.getFotos()));
            DonacionIndependiente donacionInd = gestorDonaciones.getDonacionIndependienteByUUID(uuid);

            incentivosService.marcarEntregada(uuid);

            avisarSinInterrumpir("la entrega exitosa de " + uuid, () -> {
                notificacionDispatcherService.notificar(donacionInd.getDonacion().getDonante().getMediosDeContacto(),
                        "Su donación fue entregada! Comprobante: " + notificacionLogistica.getCamion() + " " + notificacionLogistica.getFechaHora(),
                        donacionInd.getDonacion().getDonante().getId());
                ArrayList<Contacto> contactosEntidad = new ArrayList<>();
                contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), TipoContacto.WHATSAPP));
                contactosEntidad.add(new Contacto(donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getTelefono(), TipoContacto.SMS));
                notificacionDispatcherService.notificar(contactosEntidad,
                        "Su donación fue entregada! Comprobante: " + notificacionLogistica.getCamion() + " " + notificacionLogistica.getFechaHora(),
                        donacionInd.getNecesidad().getCampania().getEntidadBeneficiaria().getUuid());
            });
        }
    }
}
