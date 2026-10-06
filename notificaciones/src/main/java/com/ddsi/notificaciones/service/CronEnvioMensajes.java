package com.ddsi.notificaciones.service;

// import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CronEnvioMensajes {

    // @Autowired
    // private GestorNotificaciones gestorNotificaciones;

    // @Scheduled(cron = "0 */1 * * * *")
    // public void cron() {
    //     System.out.println("CRON EJECUTA - INICIO");
    //
    //     gestorNotificaciones.procesarNotificaciones();
    //
    //     System.out.println("CRON EJECUTA - FIN");
    // }

    @Scheduled(fixedRate = 10000)
    public void cron2() {
        System.out.println("CRON EJECUTA: " + java.time.Instant.now());
    }
}
