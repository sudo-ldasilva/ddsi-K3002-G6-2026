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

    private static final List<GrupoNavegacion> ITEMS = List.of(
            new GrupoNavegacion("Entregas", List.of(
                    new Enlace("Galería de entregas", "Fotos y datos de las donaciones recibidas.", "/donaciones-entregadas"),
                    new Enlace("Mapa de donaciones", "Ubicá cada entrega y consultá su detalle.", "/mapa-de-donaciones"))),
            new GrupoNavegacion("Donar", List.of(
                    new Enlace("Quiero donar", "Publicá bienes y coordiná su entrega.", "/registro"),
                    new Enlace("Cómo funciona", "Conocé el recorrido de cada donación.", "/#inicio"))),
            new GrupoNavegacion("Recibir ayuda", List.of(
                    new Enlace("Soy una organización", "Registrá tu entidad y sus necesidades.", "/registro"),
                    new Enlace("Preguntas frecuentes", "Todo lo que necesitás para comenzar.", "/#accesos"))),
            new GrupoNavegacion("Acerca de", List.of(
                    new Enlace("Nuestra misión", "Tecnología al servicio de la solidaridad.", "/#inicio"),
                    new Enlace("Transparencia", "Cómo cuidamos y seguimos cada aporte.", "/donaciones-entregadas")))
    );

    private static final List<GrupoNavegacion> FOOTER = List.of(
            new GrupoNavegacion("Donar", List.of(
                    new Enlace("Quiero donar", null, "/registro"),
                    new Enlace("Cómo funciona", null, "/#inicio"),
                    new Enlace("Qué puedo donar", null, "/#donaciones"),
                    new Enlace("Seguimiento", null, "/iniciar-sesion"))),
            new GrupoNavegacion("Recibir ayuda", List.of(
                    new Enlace("Registrar organización", null, "/registro"),
                    new Enlace("Buscar donaciones", null, "/donaciones-entregadas"),
                    new Enlace("Requisitos", null, "/informacion-legal#terminos"),
                    new Enlace("Centro de ayuda", null, "/#accesos"))),
            new GrupoNavegacion("DonaTrack", List.of(
                    new Enlace("Nuestra misión", null, "/#inicio"),
                    new Enlace("Transparencia", null, "/donaciones-entregadas"),
                    new Enlace("Impacto", null, "/mapa-de-donaciones"),
                    new Enlace("Contacto", null, "mailto:privacidad@donatrack.org")))
    );

    public List<GrupoNavegacion> items() {
        return ITEMS;
    }

    public List<GrupoNavegacion> gruposFooter() {
        return FOOTER;
    }
}
