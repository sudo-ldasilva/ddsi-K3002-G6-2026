package com.ddsi.autenticacion.controller;

import com.ddsi.autenticacion.config.PropiedadesAutorizacion;
import com.ddsi.autenticacion.domain.MotivoRechazo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

/** Páginas propias del flujo de ingreso: rechazo y cierre de sesión (local + Keycloak). */
@Controller
public class AccesoController {

    private final PropiedadesAutorizacion props;

    public AccesoController(PropiedadesAutorizacion props) {
        this.props = props;
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado(@RequestParam(defaultValue = "") String motivo,
                                 Model model, HttpServletResponse response) {
        MotivoRechazo rechazo = MotivoRechazo.desdeCodigo(motivo);
        model.addAttribute("mensaje", rechazo != null
                ? rechazo.getDescripcion()
                : "No se pudo completar el ingreso con Google. Probá de nuevo.");
        model.addAttribute("urlFrontend", props.frontendUrl());
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        return "acceso-denegado";
    }

    /**
     * Cierra la sesión de este servicio y la de Keycloak, y vuelve al frontend.
     * El frontend redirige acá después de su propio logout.
     */
    @GetMapping("/salir")
    public void salir(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();

        UriComponentsBuilder logoutKeycloak = UriComponentsBuilder.fromUriString(props.keycloak().logoutUri())
                .queryParam("client_id", props.keycloak().clientId())
                .queryParam("post_logout_redirect_uri", props.frontendUrl() + "/");
        if (autenticacion != null && autenticacion.getPrincipal() instanceof OidcUser usuario) {
            logoutKeycloak.queryParam("id_token_hint", usuario.getIdToken().getTokenValue());
        }

        new SecurityContextLogoutHandler().logout(request, response, autenticacion);
        response.sendRedirect(logoutKeycloak.encode().build().toUriString());
    }
}
