package com.ddsi.frontend.config;

import com.ddsi.frontend.model.Enlace;
import com.ddsi.frontend.model.GrupoNavegacion;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Contenido de la barra superior y del footer. Las plantillas lo leen como bean:
 * ${@navegacion.items()} y ${@navegacion.gruposFooter()}.
 */
@Component("navegacion")
public class Navegacion {

    private static final String PREGUNTAS_FRECUENTES = "/requisitos#preguntas-frecuentes";

    private static final List<GrupoNavegacion> ITEMS = List.of(
            new GrupoNavegacion("Entregas", List.of(
                    new Enlace("Galería de entregas", "Fotos y datos de cada entrega.", "/donaciones-entregadas"),
                    new Enlace("Mapa de donaciones", "Ubicá cada entrega en el mapa.", "/mapa-de-donaciones"),
                    new Enlace("Ranking de donantes", "Quiénes más donaron cada mes.", "/ranking-donantes"))),
            new GrupoNavegacion("Donar", List.of(
                    new Enlace("Quiero donar", "Cómo donar y dónde entregar.", "/quiero-donar"),
                    new Enlace("Requisitos", "Qué se puede donar y qué llevar.", "/requisitos"),
                    new Enlace("Depósitos", "Ubicación de cada depósito.", "/depositos"))),
            // Enlace directo (sin desplegable) a las preguntas frecuentes de /requisitos.
            GrupoNavegacion.enlaceDirecto("Preguntas frecuentes", PREGUNTAS_FRECUENTES),
            // La galería de entregas (/donaciones-entregadas) va solo en "Entregas": si también estuviera acá,
            // las dos secciones se marcarían como activas en esa página.
            new GrupoNavegacion("Acerca de", List.of(
                    new Enlace("Nuestra misión", "Tecnología al servicio de la solidaridad.", "/#inicio"))));

    // Footer: sin "Contacto" (lo reemplazan los íconos de redes sociales).
    // Tres columnas de tres enlaces para que no queden huecos.
    private static final List<GrupoNavegacion> FOOTER = List.of(
            new GrupoNavegacion("Donar", List.of(
                    new Enlace("Quiero donar", null, "/quiero-donar"),
                    new Enlace("Requisitos", null, "/requisitos"),
                    new Enlace("Depósitos", null, "/depositos"))),
            new GrupoNavegacion("Ayuda", List.of(
                    new Enlace("Preguntas frecuentes", null, PREGUNTAS_FRECUENTES),
                    new Enlace("Buscar donaciones", null, "/donaciones-entregadas"),
                    new Enlace("Centro de ayuda", null, "/#accesos"))),
            new GrupoNavegacion("DonaTrack", List.of(
                    new Enlace("Nuestra misión", null, "/#inicio"),
                    new Enlace("Transparencia", null, "/donaciones-entregadas"),
                    new Enlace("Impacto", null, "/mapa-de-donaciones")))
    );

    public List<GrupoNavegacion> items() {
        return ITEMS;
    }

    public List<GrupoNavegacion> gruposFooter() {
        return FOOTER;
    }

    /** True si alguna opción del menú apunta a la página actual (para resaltar la sección activa). */
    public boolean esActivo(GrupoNavegacion grupo, String rutaActual) {
        if (rutaActual == null) return false;
        if (grupo.isDirecto()) return grupo.href().equals(rutaActual);
        return grupo.links().stream().anyMatch(l -> l.href().equals(rutaActual));
    }
}
