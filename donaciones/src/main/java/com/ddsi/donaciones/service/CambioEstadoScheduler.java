package com.ddsi.donaciones.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class CambioEstadoScheduler {

    private GestorDonaciones gestorDonaciones;

    @Autowired
    public CambioEstadoScheduler(GestorDonaciones gestorDonaciones) {
        this.gestorDonaciones = gestorDonaciones;
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void cambioEstado(){
        gestorDonaciones.cambiarEstadoDonacionesVencidas();
    }
}
