package com.ddsi.frontend.controller;

import com.ddsi.frontend.client.AutenticacionClient;
import com.ddsi.frontend.security.SesionFrontend;
import com.ddsi.frontend.security.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.client.RestClientException;

/**
 * Inicio de sesión con Google.
 * <p>
 * El frontend es un "proxy" del servicio de autenticación: el botón lleva al login OIDC de
 * {@code autenticacion} (que habla con Keycloak). Al terminar, autenticación redirige a
 * {@code /auth/callback}; ahí se pide {@code GET /sesion} reenviando las cookies del navegador y se
 * guarda el token + rol en la sesión del frontend.
 */
@Controller
public class AccesoController {

    private final AutenticacionClient autenticacion;
    private final SesionFrontend sesiones;
    private final String urlIngreso;

    public AccesoController(AutenticacionClient autenticacion,
                            SesionFrontend sesiones,
                            @Value("${servicios.autenticacion.direccion}") String urlAutenticacion,
                            @Value("${servicios.autenticacion.registration-id:keycloak}") String registrationId) {
        this.autenticacion = autenticacion;
        this.sesiones = sesiones;
        this.urlIngreso = sinBarraFinal(urlAutenticacion) + "/oauth2/authorization/" + registrationId;
    }

    @GetMapping("/iniciar-sesion")
    public String iniciarSesion(Model model) {
        model.addAttribute("urlIngreso", urlIngreso);
        return "iniciar-sesion";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }

    /** Vuelta del login del servicio de autenticación: guarda la sesión en el frontend. */
    @GetMapping("/auth/callback")
    public String callback(HttpServletRequest request, RedirectAttributes redirect) {
        HttpSession sesionHttp = request.getSession(true);
        sesiones.cerrar(sesionHttp);
        String cookies = request.getHeader(HttpHeaders.COOKIE);
        if (cookies == null || cookies.isBlank()) {
            redirect.addFlashAttribute("mensaje", "No se recibió la sesión del servicio de autenticación.");
            return "redirect:/iniciar-sesion?error";
        }
        try {
            SesionUsuario sesion = autenticacion.sesion(cookies);
            if (sesion == null || sesion.accessToken() == null) {
                redirect.addFlashAttribute("mensaje", "El servicio de autenticación no devolvió un token.");
                return "redirect:/iniciar-sesion?error";
            }
            request.changeSessionId();
            sesiones.guardar(sesionHttp, sesion);
            return "redirect:" + destino(sesion.rol());
        } catch (RestClientException e) {
            redirect.addFlashAttribute("mensaje", "No pudimos completar el ingreso. Probá de nuevo.");
            return "redirect:/iniciar-sesion?error";
        }
    }

    /** Punto de entrada del botón "Ingresar con Google" en modo demostración (sin login real). */
    @GetMapping("/iniciar-sesion/google")
    public String ingresarConGoogle(RedirectAttributes redirect) {
        redirect.addFlashAttribute("mensaje", "El inicio de sesión con Google todavía no está disponible.");
        return "redirect:/iniciar-sesion";
    }

    private static String destino(String rol) {
        return switch (rol == null ? "" : rol) {
            case "ADMIN" -> "/admin/deposito";
            case "ENTIDAD_BENEFICIARIA" -> "/entidad/mis-necesidades";
            case "DONANTE" -> "/donante/mis-donaciones";
            case "CHOFER" -> "/chofer/mis-rutas";
            default -> "/acceso-denegado";
        };
    }

    private static String sinBarraFinal(String url) {
        if (url == null || url.isBlank()) return "";
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
