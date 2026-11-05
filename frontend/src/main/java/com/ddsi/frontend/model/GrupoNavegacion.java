package com.ddsi.frontend.model;

import java.util.List;

/** Un menú de la barra superior o una columna del footer. */
public record GrupoNavegacion(String etiqueta, List<Enlace> links) {
    public String getEtiqueta() { return etiqueta; }
    public String getTitulo() { return etiqueta; }
    public List<Enlace> getLinks() { return links; }
}
