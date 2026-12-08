package com.ddsi.donaciones.service;

import com.ddsi.donaciones.dto.NotificacionLogisticaDTO;

public interface StrategyNotificacionLogistica {

    void procesarNotificacionLogistica(NotificacionLogisticaDTO notificacionLogisticaDTO);

    /**
     * Avisa al donante y a la entidad sin que un error del servicio de notificaciones deshaga el cambio de estado.
     * Logística borra cada notificación apenas la entrega, así que si el aviso hiciera fallar la transacción el
     * cambio de estado se perdería para siempre y el seguimiento nunca se actualizaría.
     */
    default void avisarSinInterrumpir(String descripcion, Runnable aviso) {
        try {
            aviso.run();
        } catch (RuntimeException e) {
            System.out.println("[progreso-logistica] El estado se actualizó pero no se pudo avisar " + descripcion + ": " + e.getMessage());
        }
    }
}
