package com.ddsi.frontend.model;

/** Fila de la sección "Accesos" de la página de inicio. */
public record Acceso(String icono, String encabezado, String titulo, String descripcion, String accion, String href) {
    public String getIcono() { return icono; }
    public String getEncabezado() { return encabezado; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public String getAccion() { return accion; }
    public String getHref() { return href; }
}
