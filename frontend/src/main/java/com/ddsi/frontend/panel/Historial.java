package com.ddsi.frontend.panel;

import com.ddsi.frontend.model.EstadoDonacionVista;
import com.ddsi.frontend.panel.Modelos.EventoEstado;

import java.util.ArrayList;
import java.util.List;

import static com.ddsi.frontend.model.EstadoDonacionVista.*;

/**
 * Historial de estados de ejemplo (el del diseño). Cuando el servicio de donaciones exponga
 * el historial real de cada donación, reemplazar este cálculo por esos datos.
 */
public final class Historial {

    private static final List<EventoEstado> SECUENCIA = List.of(
            new EventoEstado(EN_DEPOSITO, "18 jun 2025", "09:12"),
            new EventoEstado(ASIGNACION_REALIZADA, "18 jun 2025", "11:36"),
            new EventoEstado(LISTA_PARA_ENTREGAR, "19 jun 2025", "08:10"),
            new EventoEstado(EN_TRASLADO, "19 jun 2025", "10:42"),
            new EventoEstado(ENTREGADA, "19 jun 2025", "11:31"));

    private Historial() {
    }

    public static List<EventoEstado> de(EstadoDonacionVista estado) {
        if (estado == VENCIDA) {
            return List.of(SECUENCIA.getFirst(), new EventoEstado(VENCIDA, "30 jun 2025", "18:00"));
        }
        if (estado == ENTREGA_FALLIDA) {
            List<EventoEstado> eventos = new ArrayList<>(SECUENCIA.subList(0, 4));
            eventos.add(new EventoEstado(ENTREGA_FALLIDA, "19 jun 2025", "11:54"));
            return eventos;
        }
        return SECUENCIA.subList(0, estado.ordinal() + 1);
    }
}
