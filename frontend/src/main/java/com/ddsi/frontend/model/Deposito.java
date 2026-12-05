package com.ddsi.frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Depósito donde se reciben donaciones en persona.
 * DepositosService lo arma a partir de GET /direcciones/depositos del servicio de donaciones
 * (latitud y longitud pueden ser null: ese depósito no aparece en el mapa, solo en el listado).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Deposito {
    public String id;
    public String nombre;
    public String direccion;
    public Double latitud;
    public Double longitud;

    public Deposito() {
    }

    public Deposito(String id, String nombre, String direccion, Double latitud, Double longitud) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    /** Texto donde busca el buscador de depósitos (dirección y nombre). */
    public String getTextoBusqueda() {
        return String.join(" ", direccion == null ? "" : direccion, nombre == null ? "" : nombre);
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
