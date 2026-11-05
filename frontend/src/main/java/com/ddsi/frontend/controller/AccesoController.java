package com.ddsi.frontend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

/**
 * Inicio de sesión y registro. El servicio de autenticación todavía no expone endpoints,
 * así que por ahora el acceso es de demostración (como en el diseño): no valida credenciales
 * y lleva al panel del rol elegido.
 * TODO: validar contra el servicio de autenticación y guardar el usuario en la sesión.
 */
@Controller
public class AccesoController {

    private static final Map<String, String> PANEL_POR_ROL = Map.of(
            "DONANTE", "/donante/mis-donaciones",
            "ENTIDAD", "/entidad/mis-necesidades",
            "ADMIN", "/admin/deposito");

    @GetMapping("/iniciar-sesion")
    public String iniciarSesion() {
        return "iniciar-sesion";
    }

    @PostMapping("/iniciar-sesion")
    public String procesarInicioSesion(@RequestParam(defaultValue = "DONANTE") String rol, RedirectAttributes redirect) {
        redirect.addFlashAttribute("mensaje",
                "Acceso de demostración: el inicio de sesión todavía no está conectado al servicio de autenticación.");
        return "redirect:" + PANEL_POR_ROL.getOrDefault(rol, PANEL_POR_ROL.get("DONANTE"));
    }

    @GetMapping("/registro")
    public String registro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(@RequestParam(defaultValue = "DONANTE") String tipoCuenta, RedirectAttributes redirect) {
        redirect.addFlashAttribute("mensaje",
                "Cuenta de demostración: el registro todavía no está conectado al servicio de autenticación.");
        return "redirect:" + PANEL_POR_ROL.getOrDefault(tipoCuenta, PANEL_POR_ROL.get("DONANTE"));
    }
}
