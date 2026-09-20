package com.ddsi.donaciones.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ContadorDonacionesScheduler {

    @Autowired
    private GestorEntidadesBeneficiarias gestorEntidadesBeneficiarias;

    @Scheduled(cron = "0 0 0 1 1,5,9 *")
    public void reiniciarContadoresDeDonaciones(){
        gestorEntidadesBeneficiarias.reiniciarContadoresDeDonaciones();
    }
}
