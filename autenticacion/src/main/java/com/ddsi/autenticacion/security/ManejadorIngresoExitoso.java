package com.ddsi.autenticacion.security;

import com.ddsi.autenticacion.config.PropiedadesAutorizacion;
import com.ddsi.autenticacion.controller.SesionController;
import com.ddsi.autenticacion.dto.CanjeIngresoDTO;
import com.ddsi.autenticacion.dto.SesionResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Al terminar el login con Keycloak arma la sesión (token + rol), la guarda bajo un código de un solo uso
 * y redirige al frontend con ese código. El frontend lo canjea servidor a servidor en GET /sesion/canje.
 */
@Component
public class ManejadorIngresoExitoso implements AuthenticationSuccessHandler {

    private final SesionController sesionController;
    private final AlmacenCodigosIngreso almacen;
    private final PropiedadesAutorizacion props;

    public ManejadorIngresoExitoso(SesionController sesionController,
                                   AlmacenCodigosIngreso almacen,
                                   PropiedadesAutorizacion props) {
        this.sesionController = sesionController;
        this.almacen = almacen;
        this.props = props;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication autenticacion) throws IOException {
        try {
            SesionResponseDTO sesion = sesionController.sesion(autenticacion, request, response);
            // Cookie de la sesión HTTP de este servicio: el frontend la usa para renovar el token (GET /sesion).
            String cookieSesion = request.getServletContext().getSessionCookieConfig().getName()
                    + "=" + request.getSession().getId();
            String codigo = almacen.emitir(new CanjeIngresoDTO(sesion, cookieSesion));
            response.sendRedirect(urlFrontendCallback() + "?codigo=" + URLEncoder.encode(codigo, StandardCharsets.UTF_8));
        } catch (ResponseStatusException e) {
            response.sendRedirect(request.getContextPath() + "/acceso-denegado?motivo=error_autenticacion");
        }
    }

    private String urlFrontendCallback() {
        String base = props.frontendUrl();
        if (base != null && base.endsWith("/")) base = base.substring(0, base.length() - 1);
        return base + "/auth/callback";
    }
}
