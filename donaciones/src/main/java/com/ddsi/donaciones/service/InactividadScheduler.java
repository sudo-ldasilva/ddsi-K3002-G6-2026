package com.ddsi.donaciones.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class InactividadScheduler {

    private final GestorDonantes gestorDonantes;

    @Autowired
    public InactividadScheduler(GestorDonantes gestorDonantes) {
        this.gestorDonantes = gestorDonantes;
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void inactividad(){
        gestorDonantes.notificarDonantesInactivos();
    }
}
