package com.ddsi.frontend.controller;

import com.ddsi.frontend.model.EstadoDonacionVista;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Atributos disponibles en todas las plantillas. */
@ControllerAdvice
public class ModeloGlobal {

    private static final Map<String, EstadoDonacionVista> ESTADOS = Arrays.stream(EstadoDonacionVista.values())
            .collect(Collectors.toUnmodifiableMap(Enum::name, Function.identity()));

    /** Estados en el orden del recorrido de una donación (para selects de filtro). */
    @ModelAttribute("listaEstados")
    public EstadoDonacionVista[] listaEstados() {
        return EstadoDonacionVista.values();
    }

    /** Ruta de la página actual (para resaltar la sección activa del menú). */
    @ModelAttribute("rutaActual")
    public String rutaActual(jakarta.servlet.http.HttpServletRequest request) {
        String contexto = request.getContextPath();
        String ruta = request.getRequestURI();
        return ruta.startsWith(contexto) ? ruta.substring(contexto.length()) : ruta;
    }

    /** Uso en plantillas: ${estados['ENTREGADA']}. */
    @ModelAttribute("estados")
    public Map<String, EstadoDonacionVista> estados() {
        return ESTADOS;
    }
}
