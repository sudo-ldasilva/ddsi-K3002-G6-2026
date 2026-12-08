package com.ddsi.frontend.model;

import java.util.List;

/**
 * Un menú de la barra superior o una columna del footer.
 * Si tiene {@code href} es un enlace directo (sin desplegable) y {@code links} queda vacío.
 */
public record GrupoNavegacion(String etiqueta, List<Enlace> links, String href) {

    public GrupoNavegacion(String etiqueta, List<Enlace> links) {
        this(etiqueta, links, null);
    }

    /** Opción de la barra superior que lleva directo a una página, sin desplegable. */
    public static GrupoNavegacion enlaceDirecto(String etiqueta, String href) {
        return new GrupoNavegacion(etiqueta, List.of(), href);
    }

    public String getEtiqueta() { return etiqueta; }
    public String getTitulo() { return etiqueta; }
    public List<Enlace> getLinks() { return links; }
    public String getHref() { return href; }
    public boolean isDirecto() { return href != null; }
}
