package com.ddsi.frontend.controller;

import com.ddsi.frontend.client.AutenticacionClient;
import com.ddsi.frontend.security.SesionFrontend;
import com.ddsi.frontend.security.SesionUsuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.client.RestClientException;

/**
 * Inicio de sesión con Google.
 * <p>
 * El frontend es un "proxy" del servicio de autenticación: el botón lleva al login OIDC de
 * {@code autenticacion} (que habla con Keycloak). Al terminar, autenticación redirige a
 * {@code /auth/callback}; ahí se canjea el código
 * de un solo uso que viene en la URL ({@code GET /sesion/canje}) y se guarda el token + rol en la sesión del frontend.
 */
@Controller
public class AccesoController {

    private static final Logger log = LoggerFactory.getLogger(AccesoController.class);

    private final AutenticacionClient autenticacion;
    private final SesionFrontend sesiones;
    private final String urlIngreso;

    public AccesoController(AutenticacionClient autenticacion,
                            SesionFrontend sesiones,
                            @Value("${servicios.autenticacion.direccion_browser}") String urlAutenticacion,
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

    /** Vuelta del login del servicio de autenticación: canjea el código y guarda la sesión en el frontend. */
    @GetMapping("/auth/callback")
    public String callback(@RequestParam(required = false) String codigo,
                           HttpServletRequest request, RedirectAttributes redirect) {
        if (codigo == null || codigo.isBlank()) {
            redirect.addFlashAttribute("mensaje", "No se recibió el código de ingreso del servicio de autenticación.");
            return "redirect:/iniciar-sesion?error";
        }
        HttpSession sesionHttp = request.getSession(true);
        sesiones.cerrar(sesionHttp);
        try {
            AutenticacionClient.CanjeIngreso canje = autenticacion.canjear(codigo);
            SesionUsuario sesion = canje == null ? null : canje.sesion();
            if (sesion == null || sesion.accessToken() == null) {
                redirect.addFlashAttribute("mensaje", "El servicio de autenticación no devolvió un token.");
                return "redirect:/iniciar-sesion?error";
            }
            request.changeSessionId();
            sesiones.guardar(sesionHttp, sesion);
            sesiones.guardarCookieAutenticacion(sesionHttp, canje.cookieSesion());
            return "redirect:" + destino(sesion.rol());
        } catch (RestClientException e) {
            log.warn("No se pudo canjear el código de ingreso: {}", e.getMessage());
            redirect.addFlashAttribute("mensaje", "No pudimos completar el ingreso. Probá de nuevo.");
            return "redirect:/iniciar-sesion?error";
        }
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
