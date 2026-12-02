package com.ddsi.frontend.controller;

import com.ddsi.frontend.security.SesionFrontend;
import com.ddsi.frontend.security.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Set;

/**
 * SOLO PARA DESARROLLO (perfil "dev"): ingresa con un rol sin pasar por el servicio de autenticación,
 * para revisar estética y accesibilidad de los paneles.
 * Uso: http://127.0.0.1:8084/dev/ingresar?rol=ADMIN  (ADMIN | DONANTE | ENTIDAD_BENEFICIARIA | CHOFER)
 * Opcional: &referenciaId=<uuid del donante/entidad> para que los paneles carguen datos reales.
 * Para quitarlo: borrar este archivo.
 */
@Profile("dev")
@Controller
public class IngresoDevController {

    private static final Set<String> ROLES = Set.of("ADMIN", "DONANTE", "ENTIDAD_BENEFICIARIA", "CHOFER");

    private final SesionFrontend sesiones;

    public IngresoDevController(SesionFrontend sesiones) {
        this.sesiones = sesiones;
    }

    @GetMapping("/dev/ingresar")
    public String ingresar(@RequestParam String rol,
                           @RequestParam(required = false) String referenciaId,
                           HttpServletRequest request) {
        String rolNormalizado = rol.trim().toUpperCase();
        if (!ROLES.contains(rolNormalizado)) return "redirect:/acceso-denegado";

        // Cambia de rol limpio: descarta la sesión anterior.
        var anterior = request.getSession(false);
        if (anterior != null) anterior.invalidate();

        SesionUsuario sesion = new SesionUsuario(
                "dev-token", "Bearer", null,
                "dev-" + rolNormalizado.toLowerCase(),
                rolNormalizado.toLowerCase() + "@dev.local",
                "Usuario " + rolNormalizado,
                rolNormalizado,
                referenciaId);
        sesiones.guardar(request.getSession(true), sesion);

        return "redirect:" + switch (rolNormalizado) {
            case "ADMIN" -> "/admin/deposito";
            case "ENTIDAD_BENEFICIARIA" -> "/entidad/mis-necesidades";
            case "DONANTE" -> "/donante/mis-donaciones";
            default -> "/chofer/mis-rutas";
        };
    }
}
