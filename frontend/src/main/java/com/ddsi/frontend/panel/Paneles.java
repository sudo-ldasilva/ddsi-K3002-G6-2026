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
    private final String nombreDeposito;

    public Paneles(DatosPanel datos,
                   @org.springframework.beans.factory.annotation.Value("${frontend.deposito.nombre:Depósito Central}") String nombreDeposito) {
        this.datos = datos;
        this.nombreDeposito = nombreDeposito;
    }

    /** Nombre del depósito desde el que opera la administración (frontend.deposito.nombre). */
    public String getNombreDeposito() {
        return nombreDeposito;
    }

    public PanelRol de(String rol) {
        return switch (rol) {
            case "DONANTE" -> new PanelRol(rol, "Cuenta donante", List.of(
                    new ItemMenu("Mis donaciones", "/donante/mis-donaciones", "box"),
                    new ItemMenu("Seguimiento", "/donante/seguimiento", "truck"),
                    new ItemMenu("Incentivos", "/donante/incentivos", "award"),
                    new ItemMenu("Entidades beneficiarias", "/donante/entidades-beneficiarias", "building"),
                    new ItemMenu("Dónde donar", "/donante/depositos", "pin"),
                    new ItemMenu("Mi perfil", "/donante/perfil", "user")), 6,
                    "Martina Suárez", "Martina Suárez", "MS", "Persona donante", "Persona donante", "Sostenedor",
                    "Panel de donante", false, datos.notificacionesDonante, "/donante/notificaciones",
                    "/donante/mis-donaciones", "/donante/mis-donaciones", "Mis donaciones");
            case "ENTIDAD" -> new PanelRol(rol, "Entidad beneficiaria", List.of(
                    new ItemMenu("Mis necesidades", "/entidad/mis-necesidades", "list"),
                    new ItemMenu("Asignaciones realizadas", "/entidad/donaciones-asignadas", "box"),
                    new ItemMenu("Entregas en traslado", "/entidad/entregas-en-camino", "truck"),
                    new ItemMenu("Confirmar recepción", "/entidad/confirmar-recepcion", "truck"),
                    new ItemMenu("Perfil de la entidad", "/entidad/perfil", "building")), 5,
                    "Comedor Los Pibes de Lugano", "Los Pibes de Lugano", "LP", "Comedor", "Entidad beneficiaria", null,
                    "Panel de entidad beneficiaria", false, datos.notificacionesEntidad, null, "/",
                    "/entidad/mis-necesidades", "Mis necesidades");
            // La página principal de la administración es el depósito.
            case "ADMIN" -> new PanelRol(rol, "Administración", List.of(
                    new ItemMenu("Depósito", "/admin/deposito", "list"),
                    new ItemMenu("Ingreso al depósito", "/admin/deposito/registrar-donacion", "box"),
                    new ItemMenu("Asignar donación", "/admin/asignaciones-pendientes", "route"),
                    new ItemMenu("Registrar donante", "/admin/donantes/nuevo", "userPlus"),
                    new ItemMenu("Importar CSV", "/admin/donantes/importar", "upload"),
                    new ItemMenu("Camiones", "/admin/camiones", "truck")), 6,
                    "Sofía Romero", "Sofía Romero", "SR", "Administradora", "Persona administradora", null,
                    nombreDeposito, true, null, null, "/admin/deposito",
                    "/admin/deposito", "Depósito");
            case "CHOFER" -> new PanelRol(rol, "Chofer", List.of(
                    new ItemMenu("Mis rutas", "/chofer/mis-rutas", "route"),
                    new ItemMenu("Mi perfil", "/chofer/perfil", "user")), 2,
                    datos.chofer.nombre(), datos.chofer.nombre(), datos.chofer.iniciales(), "Chofer", "Chofer", null,
                    "Panel de chofer", false, null, null, "/chofer/mis-rutas",
                    "/chofer/mis-rutas", "Mis rutas");
            default -> throw new IllegalArgumentException("Rol desconocido: " + rol);
        };
    }
}
