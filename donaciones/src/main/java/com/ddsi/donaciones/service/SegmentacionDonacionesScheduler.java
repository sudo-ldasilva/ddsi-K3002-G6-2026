package com.ddsi.donaciones.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class SegmentacionDonacionesScheduler {

    @Autowired
    private GestorDonaciones gestorDonaciones;

    @Scheduled(cron="0 0 0 * * *")
    public void segmentarDonaciones(){
        gestorDonaciones.segmentarDonaciones();
    }
}
