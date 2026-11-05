package com.ddsi.frontend.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Datos de una donación entregada listos para mostrar en las páginas públicas
 * (inicio, galería de entregas y mapa).
 */
public record DonacionEntregada(
        String id,
        String categoria,
        String cantidad,
        String entidad,
        String ubicacion,
        String fecha,
        String etiquetaFoto,
        String fotoUrl,
        Double latitud,
        Double longitud) {

    // Getters estilo JavaBean para que Thymeleaf/SpEL pueda leer las propiedades.
    public String getId() { return id; }
    public String getCategoria() { return categoria; }
    public String getCantidad() { return cantidad; }
    public String getEntidad() { return entidad; }
    public String getUbicacion() { return ubicacion; }
    public String getFecha() { return fecha; }
    public String getEtiquetaFoto() { return etiquetaFoto; }
    public String getFotoUrl() { return fotoUrl; }
    public Double getLatitud() { return latitud; }
    public Double getLongitud() { return longitud; }

    /** Representación simple para el mapa (Thymeleaf la serializa a JavaScript). */
    public Map<String, Object> paraMapa() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("id", id);
        datos.put("categoria", categoria);
        datos.put("cantidad", cantidad);
        datos.put("entidad", entidad);
        datos.put("ubicacion", ubicacion);
        datos.put("fecha", fecha);
        datos.put("etiquetaFoto", etiquetaFoto);
        datos.put("latitud", latitud);
        datos.put("longitud", longitud);
        return datos;
    }
}
