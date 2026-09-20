package com.ddsi.donaciones.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class InactividadScheduler {

    @Autowired
    private GestorDonantes gestorDonantes;

    @Scheduled(cron = "0 0 8 * * *")
    public void inactividad(){
        gestorDonantes.notificarDonantesInactivos();
    }
}
