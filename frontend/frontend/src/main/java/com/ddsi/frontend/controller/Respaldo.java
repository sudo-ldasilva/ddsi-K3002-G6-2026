package com.ddsi.frontend.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.client.RestClientException;

import java.util.function.Supplier;

/**
 * Pide los datos reales a los servicios y, si alguno no responde, usa los datos de ejemplo
 * y avisa en la pantalla (atributos "datosDeDemostracion" y "avisoDemostracion").
 */
final class Respaldo {

    private static final Logger log = LoggerFactory.getLogger(Respaldo.class);

    private Respaldo() {
    }

    static <T> T conRespaldo(Model model, String servicio, Supplier<T> real, Supplier<T> ejemplo) {
        try {
            return real.get();
        } catch (RestClientException | IllegalStateException e) {
            log.warn("Sin datos de {}: {}", servicio, e.getMessage());
            model.addAttribute("datosDeDemostracion", true);
            model.addAttribute("avisoDemostracion",
                    "No pudimos conectarnos con " + servicio + ". Se muestran datos de ejemplo y los cambios no se guardan.");
            return ejemplo.get();
        }
    }

    /**
     * Pide los datos reales y, si el servicio no responde, avisa del error y devuelve el valor vacío:
     * nunca muestra datos de ejemplo (atributo "avisoDemostracion" lo muestra el shell del panel).
     */
    static <T> T conAviso(Model model, String servicio, Supplier<T> real, Supplier<T> vacio) {
        try {
            return real.get();
        } catch (RestClientException | IllegalStateException e) {
            log.warn("Sin datos de {}: {}", servicio, e.getMessage());
            model.addAttribute("avisoDemostracion", "No pudimos conectarnos con " + servicio + ". Probá de nuevo en unos minutos.");
            return vacio.get();
        }
    }

    /** True si la pantalla está mostrando datos de ejemplo (las acciones se aplican solo en memoria). */
    static boolean esDemostracion(Model model) {
        return Boolean.TRUE.equals(model.getAttribute("datosDeDemostracion"));
    }
}
