package com.ddsi.frontend.model;

/**
 * Estados de una donación independiente, tal como los expone el servicio de donaciones
 * (EstadoDeDonacion), con la etiqueta que se muestra en pantalla.
 * El estilo de cada estado está en static/css/donatrack.css (.estado-NOMBRE).
 */
public enum EstadoDonacionVista {
    EN_DEPOSITO("En depósito"),
    ASIGNACION_REALIZADA("Asignación realizada"),
    LISTA_PARA_ENTREGAR("Lista para entregar"),
    EN_TRASLADO("En traslado"),
    ENTREGADA("Entregada"),
    ENTREGA_FALLIDA("Entrega fallida"),
    VENCIDA("Vencida");

    private final String etiqueta;

    EstadoDonacionVista(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
