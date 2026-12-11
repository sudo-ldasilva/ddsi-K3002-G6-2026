package com.ddsi.logistica.tareas;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

import com.ddsi.logistica.service.GestorEntrega;

@Component
public class ControlConfirmacionesEntrega {

    private static final Logger log = LoggerFactory.getLogger(ControlConfirmacionesEntrega.class);

    private final GestorEntrega gestorEntrega;

    public ControlConfirmacionesEntrega(GestorEntrega gestorEntrega) {
        this.gestorEntrega = gestorEntrega;
    }

    @Scheduled(cron = "${logistica.confirmaciones.cron:0 * * * * *}")
    public void marcarEntregasNoConfirmadas() {
        int marcadas = gestorEntrega.registrarEntregasNoConfirmadas(
                LocalDateTime.now()
        );

        if (marcadas > 0) {
            log.info("{} entregas pasaron a NO_RECIBIDA", marcadas);
        }
    }
}
