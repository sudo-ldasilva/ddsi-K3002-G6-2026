package com.ddsi.incentivos.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ActualizarProgresoScheduler {

    @Autowired
    private GestorIncentivos gestorIncentivos;

    @Scheduled(cron = "0 0 30 * * *")
    public void actualizarProgreso(){
        gestorIncentivos.actualizarProgreso();
    }

}
