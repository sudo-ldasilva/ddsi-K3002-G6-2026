package com.ddsi.frontend.client;

import com.ddsi.frontend.security.SesionUsuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

/**
 * Cliente HTTP del servicio de autenticación (por defecto http://localhost:8085).
 * Se usa para:
 * <ul>
 *   <li>canjear el código de ingreso por la sesión (token de Keycloak),</li>
 *   <li>dar de alta el usuario de un donante registrado en el depósito, así puede ingresar con Google.</li>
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

    /** UsuarioResponseDTO del servicio de autenticacion. */
    public record UsuarioApi(UUID id, String email, String nombre, String rol, UUID referenciaId, boolean activo) {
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

    /** POST /api/admin/usuarios */
    public void crearUsuario(UsuarioPedido usuario, String tokenAdministrador) {
        restClient.post().uri("/api/admin/usuarios")
                .header("Authorization", "Bearer " + tokenAdministrador)
                .body(usuario).retrieve().toBodilessEntity();
    }

    /** GET /api/admin/usuarios */
    public List<UsuarioApi> listarUsuarios(String tokenAdministrador) {
        List<UsuarioApi> usuarios = restClient.get().uri("/api/admin/usuarios")
                .header("Authorization", "Bearer " + tokenAdministrador)
                .retrieve().body(new ParameterizedTypeReference<>() {});
        return usuarios == null ? List.of() : usuarios;
    }

    /** DELETE /api/admin/usuarios/{id}/datos: elimina fisicamente el usuario en Keycloak. */
    public void eliminarUsuario(UUID id, String tokenAdministrador) {
        restClient.delete().uri("/api/admin/usuarios/{id}/datos", id)
                .header("Authorization", "Bearer " + tokenAdministrador)
                .retrieve().toBodilessEntity();
    }

    /** DELETE /api/admin/usuarios/por-referencia/{referenciaId}: elimina el acceso del donante/entidad. */
    public void eliminarPorReferencia(UUID referenciaId, String tokenAdministrador) {
        restClient.delete().uri("/api/admin/usuarios/por-referencia/{referenciaId}", referenciaId)
                .header("Authorization", "Bearer " + tokenAdministrador)
                .retrieve().toBodilessEntity();
    }
}
