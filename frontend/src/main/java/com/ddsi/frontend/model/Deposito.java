package com.ddsi.frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Depósito donde se reciben donaciones en persona.
 * Es también el formato esperado del endpoint de depósitos (ver DepositosClient):
 * [{ "id": "...", "nombre": "...", "direccion": "...", "zona": "CABA Sur",
 *    "tiposDeBien": ["Alimentos", "Indumentaria"], "latitud": -34.6, "longitud": -58.4 }]
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Deposito {
    public String id;
    public String nombre;
    public String direccion;
    /** Zona o barrio, para el buscador por zona. */
    public String zona;
    /** Tipos de bien que recibe el depósito, para el filtro. */
    public List<String> tiposDeBien = List.of();
    public Double latitud;
    public Double longitud;

    public Deposito() {
    }

    public Deposito(String id, String nombre, String direccion, String zona, List<String> tiposDeBien,
                    Double latitud, Double longitud) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.zona = zona;
        this.tiposDeBien = tiposDeBien;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    /** Texto donde busca el buscador por zona (zona, dirección y nombre). */
    public String getTextoBusqueda() {
        return String.join(" ", zona == null ? "" : zona, direccion == null ? "" : direccion, nombre == null ? "" : nombre);
    }

    /** Tipos de bien separados por "|" para el filtro del listado. */
    public String getTiposFiltro() {
        return tiposDeBien == null ? "" : "|" + String.join("|", tiposDeBien) + "|";
    }

    /** Datos para el mapa (Thymeleaf los serializa a JavaScript). */
    public Map<String, Object> paraMapa() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("id", id);
        datos.put("nombre", nombre);
        datos.put("direccion", direccion);
        datos.put("latitud", latitud);
        datos.put("longitud", longitud);
        return datos;
    }
}
