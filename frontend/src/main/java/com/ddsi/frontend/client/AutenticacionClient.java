package com.ddsi.frontend.client;

import com.ddsi.frontend.security.SesionUsuario;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

/**
 * Cliente HTTP del servicio de autenticación (por defecto http://localhost:8085).
 * Se usa para:
 * <ul>
 *   <li>canjear el código de ingreso por la sesión (token de Keycloak),</li>
 *   <li>dar de alta los usuarios de donantes, entidades beneficiarias y choferes, así pueden ingresar con Google.</li>
 * </ul>
 * La API de administración exige el token de una persona con rol ADMIN.
 */
@Component
public class AutenticacionClient {

    /** UsuarioRequestDTO del servicio de autenticación (un único rol del sistema). */
    public record UsuarioPedido(String email, String nombre, String rol, UUID referenciaId) {
    }

    /** Respuesta de GET /sesion/canje: la sesión y la cookie de la sesión HTTP de autenticación (para renovar). */
    public record CanjeIngreso(SesionUsuario sesion, String cookieSesion) {
    }

    private final RestClient restClient;

    public AutenticacionClient(@Value("${servicios.autenticacion.direccion}") String direccion,
                               @Value("${servicios.autenticacion.timeout}") Duration timeout) {
        this.restClient = DonacionesClient.crear(direccion, timeout, timeout);
    }

    /**
     * GET /sesion/canje?codigo=... : cambia el código de un solo uso (que autenticación puso en la URL de
     * /auth/callback) por el access token de Keycloak y el rol. No usa cookies del navegador.
     */
    public CanjeIngreso canjear(String codigo) {
        return restClient.get().uri("/sesion/canje?codigo={codigo}", codigo)
                .retrieve().body(CanjeIngreso.class);
    }

    /**
     * GET /sesion con la cookie de la sesión de autenticación ({@code NOMBRE=valor}) que devolvió el canje.
     * Se arma del lado del servidor, no viene del navegador. Sirve para renovar el token vencido.
     */
    public SesionUsuario sesion(String cookies) {
        return restClient.get().uri("/sesion")
                .header(HttpHeaders.COOKIE, cookies)
                .retrieve().body(SesionUsuario.class);
    }

    /** UsuarioResponseDTO del servicio de autenticación: solo se usa el id del usuario creado. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UsuarioCreado(UUID id) {
    }

    /** POST /api/admin/usuarios. Devuelve el id del usuario en Keycloak (null si la respuesta no lo trae). */
    public UUID crearUsuario(UsuarioPedido usuario, String tokenAdministrador) {
        UsuarioCreado creado = restClient.post().uri("/api/admin/usuarios")
                .header("Authorization", "Bearer " + tokenAdministrador)
                .body(usuario).retrieve().body(UsuarioCreado.class);
        return creado == null ? null : creado.id();
    }

    /**
     * PUT /api/admin/usuarios/{id}/referencia: guarda un texto libre como referencia_id del usuario.
     * Se usa para el chofer, cuya referencia es la patente del camión (no un UUID).
     */
    public void asignarReferencia(UUID idUsuario, String referencia, String tokenAdministrador) {
        restClient.put().uri("/api/admin/usuarios/{id}/referencia", idUsuario)
                .header("Authorization", "Bearer " + tokenAdministrador)
                .body(Map.of("referenciaId", referencia)).retrieve().toBodilessEntity();
    }
}
