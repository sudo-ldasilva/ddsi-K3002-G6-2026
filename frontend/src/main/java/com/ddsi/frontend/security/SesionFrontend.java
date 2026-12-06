package com.ddsi.frontend.security;

import com.ddsi.frontend.client.AutenticacionClient;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.time.Instant;
import java.util.Optional;

/**
 * Sesión del frontend y puente con el servicio de autenticación.
 * <p>
 * El navegador inicia sesión contra {@code autenticacion} (que habla con Keycloak) y vuelve a
 * {@code /auth/callback}. Ahí se guarda el token en la sesión HTTP del frontend. Este componente:
 * <ul>
 *   <li>lee/guarda esa sesión,</li>
 *   <li>la renueva contra {@code GET /sesion} con la cookie de autenticación guardada en el servidor,</li>
 *   <li>agrega {@code Authorization: Bearer ...} a las llamadas salientes a los microservicios.</li>
 * </ul>
 */
@Component
public class SesionFrontend implements ClientHttpRequestInterceptor {

    public static final String ATRIBUTO = "DONATRACK_SESION_FRONTEND";
    /** Cookie de la sesión del servicio de autenticación; vive sólo en la sesión del servidor, nunca en el navegador. */
    public static final String ATRIBUTO_COOKIE_AUTH = "DONATRACK_COOKIE_AUTENTICACION";

    private static final Logger log = LoggerFactory.getLogger(SesionFrontend.class);
    private static final long MARGEN_RENOVACION_SEGUNDOS = 30;

    private final AutenticacionClient autenticacion;

    public SesionFrontend(AutenticacionClient autenticacion) {
        this.autenticacion = autenticacion;
    }

    public void guardar(HttpSession sesionHttp, SesionUsuario sesion) {
        if (sesionHttp != null && sesion != null) sesionHttp.setAttribute(ATRIBUTO, sesion);
    }

    public void guardarCookieAutenticacion(HttpSession sesionHttp, String cookie) {
        if (sesionHttp != null && cookie != null && !cookie.isBlank()) sesionHttp.setAttribute(ATRIBUTO_COOKIE_AUTH, cookie);
    }

    public SesionUsuario leer(HttpSession sesionHttp) {
        if (sesionHttp == null) return null;
        Object valor = sesionHttp.getAttribute(ATRIBUTO);
        return valor instanceof SesionUsuario sesion ? sesion : null;
    }

    /** Sesión actual del pedido (sin renovar el token). */
    public Optional<SesionUsuario> actual() {
        HttpSession sesionHttp = sesionHttp();
        return Optional.ofNullable(leer(sesionHttp));
    }

    /**
     * Token vigente para llamar a los microservicios. Si venció, se pide uno nuevo a
     * {@code GET /sesion} con la cookie de la sesión de autenticación que se guardó al ingresar.
     */
    public Optional<String> tokenActual() {
        HttpServletRequest request = requestActual();
        HttpSession sesionHttp = request == null ? null : request.getSession(false);
        SesionUsuario sesion = leer(sesionHttp);
        if (sesion == null) return Optional.empty();

        if (vigente(sesion)) return Optional.of(sesion.accessToken());

        // La cookie de autenticación la guardó /auth/callback; el navegador no la envía a este dominio.
        String cookies = sesionHttp.getAttribute(ATRIBUTO_COOKIE_AUTH) instanceof String c ? c : null;
        if (cookies == null || cookies.isBlank()) return Optional.empty();
        try {
            SesionUsuario renovada = autenticacion.sesion(cookies);
            guardar(sesionHttp, renovada);
            return Optional.ofNullable(renovada.accessToken());
        } catch (RestClientException e) {
            log.warn("No se pudo renovar el token contra el servicio de autenticación: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public void cerrar(HttpSession sesionHttp) {
        if (sesionHttp == null) return;
        sesionHttp.removeAttribute(ATRIBUTO);
        sesionHttp.removeAttribute(ATRIBUTO_COOKIE_AUTH);
    }

    /** Propaga el token del usuario a las llamadas que hace el frontend a las APIs. */
    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        if (request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION) == null) {
            tokenActual().ifPresent(token -> request.getHeaders().setBearerAuth(token));
        }
        return execution.execute(request, body);
    }

    private static boolean vigente(SesionUsuario sesion) {
        Instant vence = sesion.expiraEn();
        return vence == null || Instant.now().isBefore(vence.minusSeconds(MARGEN_RENOVACION_SEGUNDOS));
    }

    private static HttpServletRequest requestActual() {
        return RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes atributos
                ? atributos.getRequest()
                : null;
    }

    private static HttpSession sesionHttp() {
        HttpServletRequest request = requestActual();
        return request == null ? null : request.getSession(false);
    }
}
