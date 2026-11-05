package com.ddsi.frontend.model;

public record Enlace(String etiqueta, String descripcion, String href) {
    public String getEtiqueta() { return etiqueta; }
    public String getDescripcion() { return descripcion; }
    public String getHref() { return href; }
}
