package com.ddsi.frontend.panel;

import com.ddsi.frontend.panel.Modelos.ItemMenu;
import com.ddsi.frontend.panel.Modelos.PanelRol;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Configuración del shell (menú lateral, barra superior y notificaciones) de cada rol.
 * Las plantillas lo usan como ${@paneles.de('DONANTE')}.
 * TODO: tomar el usuario de la sesión cuando exista el servicio de autenticación.
 */
@Component("paneles")
public class Paneles {

    private final DatosPanel datos;

    public Paneles(DatosPanel datos) {
        this.datos = datos;
    }

    public PanelRol de(String rol) {
        return switch (rol) {
            case "DONANTE" -> new PanelRol(rol, "Cuenta donante", List.of(
                    new ItemMenu("Resumen", "#", "home"),
                    new ItemMenu("Mis donaciones", "/donante/mis-donaciones", "box"),
                    new ItemMenu("Seguimiento", "/donante/seguimiento", "truck"),
                    new ItemMenu("Incentivos", "/donante/incentivos", "award"),
                    new ItemMenu("Entidades beneficiarias", "/donante/entidades-beneficiarias", "building"),
                    new ItemMenu("Nueva donación", "#", "plus"),
                    new ItemMenu("Notificaciones", "/donante/notificaciones", "bell"),
                    new ItemMenu("Mensajes", "#", "message"),
                    new ItemMenu("Mi perfil", "#", "user")), 5,
                    "Martina Suárez", "Martina Suárez", "MS", "Persona donante", "Persona donante", "Sostenedor",
                    "Panel de donante", false, datos.notificacionesDonante, "/donante/notificaciones");
            case "ENTIDAD" -> new PanelRol(rol, "Entidad beneficiaria", List.of(
                    new ItemMenu("Resumen", "#", "home"),
                    new ItemMenu("Mis necesidades", "/entidad/mis-necesidades", "list"),
                    new ItemMenu("Asignaciones realizadas", "/entidad/donaciones-asignadas", "box"),
                    new ItemMenu("Entregas en traslado", "/entidad/entregas-en-camino", "truck"),
                    new ItemMenu("Confirmar recepción", "/entidad/confirmar-recepcion", "truck"),
                    new ItemMenu("Mensajes", "#", "message"),
                    new ItemMenu("Perfil de la entidad", "#", "building")), 5,
                    "Comedor Los Pibes de Lugano", "Los Pibes de Lugano", "LP", "Comedor", "Entidad beneficiaria", null,
                    "Panel de entidad beneficiaria", false, datos.notificacionesEntidad, null);
            case "ADMIN" -> new PanelRol(rol, "Administración", List.of(
                    new ItemMenu("Resumen", "#", "home"),
                    new ItemMenu("Registrar donante", "/admin/donantes/nuevo", "userPlus"),
                    new ItemMenu("Ingreso al depósito", "/admin/deposito/registrar-donacion", "box"),
                    new ItemMenu("Importar CSV", "/admin/donantes/importar", "upload"),
                    new ItemMenu("Depósito", "/admin/deposito", "list"),
                    new ItemMenu("Asignaciones pendientes", "/admin/asignaciones-pendientes", "route"),
                    new ItemMenu("Camiones", "/admin/camiones", "truck"),
                    new ItemMenu("Ranking de donantes", "/admin/ranking-donantes", "userPlus"),
                    new ItemMenu("Entregas", "#", "route")), 9,
                    "Sofía Romero", "Sofía Romero", "SR", "Administradora", "Persona administradora", null,
                    "Depósito Central Barracas", true, null, null);
            default -> throw new IllegalArgumentException("Rol desconocido: " + rol);
        };
    }
}
