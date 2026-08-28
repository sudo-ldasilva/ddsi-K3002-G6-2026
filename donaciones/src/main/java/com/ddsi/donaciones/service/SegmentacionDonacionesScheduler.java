package com.ddsi.donaciones.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class SegmentacionDonacionesScheduler {
    @Scheduled(cron="0 0 0 * * *")
    public void segmentarDonaciones(){
        try {
            GestorDonaciones.getInstance().segmentarDonaciones();
        } catch (Exception e) {}
    }
}
