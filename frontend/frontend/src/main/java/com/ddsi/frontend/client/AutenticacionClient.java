package com.ddsi.frontend.client;

import com.ddsi.frontend.security.SesionUsuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.UUID;

/**
 * Cliente HTTP del servicio de autenticación (por defecto http://localhost:8085).
 * Se usa para:
 * <ul>
 *   <li>obtener la sesión (token de Keycloak) del navegador que ya inició sesión allí,</li>
 *   <li>dar de alta el usuario de un donante registrado en el depósito, así puede ingresar con Google.</li>
 * </ul>
 * La API de administración exige el token de una persona con rol ADMIN.
 */
@Component
public class AutenticacionClient {

    /** UsuarioRequestDTO del servicio de autenticación (un único rol del sistema). */
    public record UsuarioPedido(String email, String nombre, String rol, UUID referenciaId) {
    }

    private final RestClient restClient;

    public AutenticacionClient(@Value("${servicios.autenticacion.direccion}") String direccion,
                               @Value("${servicios.autenticacion.timeout:3s}") Duration timeout) {
        this.restClient = DonacionesClient.crear(direccion, timeout, timeout);
    }

    /**
     * GET /sesion reenviando las cookies del navegador (incluye la sesión del servicio de autenticación).
     * Devuelve el access token de Keycloak junto con el rol del usuario.
     */
    public SesionUsuario sesion(String cookies) {
        return restClient.get().uri("/sesion")
                .header(HttpHeaders.COOKIE, cookies)
                .retrieve().body(SesionUsuario.class);
    }

    /** POST /api/admin/usuarios */
    public void crearUsuario(UsuarioPedido usuario, String tokenAdministrador) {
        restClient.post().uri("/api/admin/usuarios")
                .header("Authorization", "Bearer " + tokenAdministrador)
                .body(usuario).retrieve().toBodilessEntity();
    }
}
