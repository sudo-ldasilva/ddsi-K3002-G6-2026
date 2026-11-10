package com.ddsi.frontend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Inicio de sesión. El único método de acceso es "Ingresar con Google" (proveedor externo).
 * No hay registro propio: la cuenta se crea con los datos de Google al ingresar por primera vez.
 * TODO: integrar el inicio de sesión con Google (por ejemplo, Spring Security OAuth2 Client
 * con /oauth2/authorization/google) y redirigir al panel según el rol del usuario
 * (donante: /donante/mis-donaciones, que es su página principal).
 */
@Controller
public class AccesoController {

    @GetMapping("/iniciar-sesion")
    public String iniciarSesion() {
        return "iniciar-sesion";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }

    /** Punto de entrada del botón "Ingresar con Google" (todavía no integrado). */
    @GetMapping("/iniciar-sesion/google")
    public String ingresarConGoogle(RedirectAttributes redirect) {
        redirect.addFlashAttribute("mensaje", "El inicio de sesión con Google todavía no está disponible.");
        return "redirect:/iniciar-sesion";
    }
}
