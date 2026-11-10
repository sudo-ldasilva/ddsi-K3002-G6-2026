package com.ddsi.frontend.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

/**
 * Cliente HTTP del servicio de autenticación (por defecto http://localhost:8085).
 * Se usa para dar de alta el usuario de un donante registrado en el depósito, así puede ingresar con Google.
 * La API de administración exige el token de una persona con rol ADMIN.
 */
@Component
public class AutenticacionClient {

    /** UsuarioRequestDTO del servicio de autenticación. */
    public record UsuarioPedido(String email, String nombre, Set<String> roles, UUID referenciaId) {
    }

    private final RestClient restClient;

    public AutenticacionClient(@Value("${servicios.autenticacion.direccion}") String direccion,
                               @Value("${servicios.autenticacion.timeout:3s}") Duration timeout) {
        this.restClient = DonacionesClient.crear(direccion, timeout, timeout);
    }

    /** POST /api/admin/usuarios */
    public void crearUsuario(UsuarioPedido usuario, String tokenAdministrador) {
        restClient.post().uri("/api/admin/usuarios")
                .header("Authorization", "Bearer " + tokenAdministrador)
                .body(usuario).retrieve().toBodilessEntity();
    }
}
