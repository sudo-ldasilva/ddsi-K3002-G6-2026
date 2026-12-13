package com.ddsi.autenticacion.service;

import com.ddsi.autenticacion.config.PropiedadesAutorizacion;
import com.ddsi.autenticacion.domain.Rol;
import com.ddsi.autenticacion.domain.RolesKeycloak;
import com.ddsi.autenticacion.dto.UsuarioRequestDTO;
import com.ddsi.autenticacion.dto.UsuarioResponseDTO;
import com.ddsi.autenticacion.errors.KeycloakNoDisponibleException;
import com.ddsi.autenticacion.errors.UsuarioNotFoundException;
import com.ddsi.autenticacion.errors.UsuarioYaExistenteException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;


@Service
public class GestorUsuarios {

    public static final String ATRIBUTO_REFERENCIA = "referencia_id";

    private static final int MAX_USUARIOS_POR_ROL = 1000;
    private static final ParameterizedTypeReference<Map<String, Object>> MAPA = new ParameterizedTypeReference<>() { };
    private static final ParameterizedTypeReference<List<Map<String, Object>>> LISTA = new ParameterizedTypeReference<>() { };

    private final RestClient http = RestClient.create();
    private final PropiedadesAutorizacion.Keycloak kc;
    private final String urlAdmin;

    private String tokenAdmin;
    private Instant tokenVence = Instant.EPOCH;


    public GestorUsuarios(PropiedadesAutorizacion props) {
        this.kc = props.keycloak();
        this.urlAdmin = kc.urlInterna() + "/admin/realms/" + kc.realm();
    }

    public List<UsuarioResponseDTO> listar() {
        return llamar(this::usuariosDeTodosLosRoles);
    }

    public UsuarioResponseDTO buscar(UUID id) {
        return llamar(() -> aDto(usuario(id), rolDe(id)));
    }

    public UsuarioResponseDTO crear(UsuarioRequestDTO dto) {
        String email = dto.email().trim().toLowerCase(Locale.ROOT);
        return llamar(() -> crearEnKeycloak(dto, email));
    }

    public UsuarioResponseDTO cambiarRol(UUID id, Rol nuevo) {
        return llamar(() -> reemplazarRol(id, nuevo));
    }

    public void habilitar(UUID id) {
        ejecutar(() -> cambiarEstado(id, true));
    }

    public void deshabilitar(UUID id) {
        ejecutar(() -> cambiarEstado(id, false));
    }

    public UsuarioResponseDTO actualizarReferencia(UUID id, String referenciaId) {
        return llamar(() -> vincularReferencia(id, referenciaId));
    }

    /** Elimina físicamente el usuario en Keycloak (derecho al olvido). */
    public void eliminarDatos(UUID id) {
        ejecutar(() -> eliminarUsuario(id));
    }

    /** Elimina físicamente todos los usuarios cuyo email coincida (derecho al olvido). */
    public void eliminarDatosPorEmail(String email) {
        String buscado = email.trim().toLowerCase(Locale.ROOT);
        List<Map<String, Object>> usuarios = llamar(() ->
                get("/users?email=" + URLEncoder.encode(buscado, StandardCharsets.UTF_8) + "&exact=true", LISTA));
        if (usuarios == null || usuarios.isEmpty()) throw new UsuarioNotFoundException();
        for (Map<String, Object> usuario : usuarios) {
            eliminarUsuario(UUID.fromString((String) usuario.get("id")));
        }
    }

    /** Elimina físicamente los usuarios vinculados a la referencia indicada (donante, entidad u otro). */
    public void eliminarDatosPorReferencia(UUID referenciaId) {
        List<UsuarioResponseDTO> coincidencias = listar().stream()
                .filter(usuario -> referenciaId.equals(usuario.referenciaId()))
                .toList();
        if (coincidencias.isEmpty()) throw new UsuarioNotFoundException();
        for (UsuarioResponseDTO usuario : coincidencias) {
            eliminarUsuario(usuario.id());
        }
    }

    private List<UsuarioResponseDTO> usuariosDeTodosLosRoles() {
        List<UsuarioResponseDTO> resultado = new ArrayList<>();
        for (Rol rol : Rol.values()) {
            List<Map<String, Object>> usuarios = get(
                    "/roles/" + rol.name() + "/users?briefRepresentation=false&max=" + MAX_USUARIOS_POR_ROL, LISTA);
            if (usuarios != null) usuarios.forEach(u -> resultado.add(aDto(u, rol)));
        }
        return resultado;
    }

    private UsuarioResponseDTO crearEnKeycloak(UsuarioRequestDTO dto, String email) {
        Map<String, Object> rolKeycloak = representacionRol(dto.rol());
        UUID id = registrarUsuario(representacionUsuarioNuevo(dto, email), email);
        asignarRolOEliminarUsuario(id, rolKeycloak);
        return aDto(usuario(id), dto.rol());
    }

    private Map<String, Object> representacionUsuarioNuevo(UsuarioRequestDTO dto, String email) {
        Map<String, Object> usuario = new LinkedHashMap<>();
        usuario.put("username", email);
        usuario.put("email", email);
        usuario.put("enabled", true);
        usuario.put("emailVerified", true); // el email lo cargó un admin; permite vincular el login con Google
        if (dto.nombre() != null && !dto.nombre().isBlank()) {
            String[] partes = dto.nombre().trim().split("\\s+", 2);
            usuario.put("firstName", partes[0]);
            if (partes.length > 1) usuario.put("lastName", partes[1]);
        }
        if (dto.referenciaId() != null) {
            usuario.put("attributes", Map.of(ATRIBUTO_REFERENCIA, List.of(dto.referenciaId().toString())));
        }
        return usuario;
    }

    private UUID registrarUsuario(Map<String, Object> usuario, String email) {
        URI ubicacion;
        try {
            ResponseEntity<Void> respuesta = http.post().uri(urlAdmin + "/users")
                    .headers(h -> h.setBearerAuth(token()))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(usuario)
                    .retrieve().toBodilessEntity();
            ubicacion = respuesta.getHeaders().getLocation();
        } catch (HttpClientErrorException.Conflict e) {
            throw new UsuarioYaExistenteException(email);
        }
        if (ubicacion == null) throw new KeycloakNoDisponibleException("Keycloak no devolvió el id del usuario creado");
        String path = ubicacion.getPath();
        return UUID.fromString(path.substring(path.lastIndexOf('/') + 1));
    }

    private void asignarRolOEliminarUsuario(UUID id, Map<String, Object> rolKeycloak) {
        try {
            asignarRoles(id, List.of(rolKeycloak));
        } catch (RuntimeException e) { //no dejar una cuenta sin rol a medio crear
            eliminarUsuario(id);
            throw e;
        }
    }

    private void eliminarUsuario(UUID id) {
        http.delete().uri(urlAdmin + "/users/" + id).headers(h -> h.setBearerAuth(token())).retrieve().toBodilessEntity();
    }

    private UsuarioResponseDTO reemplazarRol(UUID id, Rol nuevo) {
        Map<String, Object> usuario = usuario(id);
        Map<String, Object> rolNuevo = representacionRol(nuevo);

        List<Map<String, Object>> sobrantes = rolesSobrantes(id, nuevo);
        if (!sobrantes.isEmpty()) quitarRoles(id, sobrantes);
        asignarRoles(id, List.of(rolNuevo)); // idempotente si ya lo tenía
        return aDto(usuario, nuevo);
    }

    private void cambiarEstado(UUID id, boolean activo) {
        // Se reenvía la representación completa para no perder atributos
        Map<String, Object> usuario = new LinkedHashMap<>(usuario(id));
        usuario.put("enabled", activo);
        guardarUsuario(id, usuario);
    }

    private UsuarioResponseDTO vincularReferencia(UUID id, String referenciaId) {
        Map<String, Object> usuario = new LinkedHashMap<>(usuario(id));
        Map<String, Object> atributos = new LinkedHashMap<>();
        if (usuario.get("attributes") instanceof Map<?, ?> existentes) {
            existentes.forEach((k, v) -> atributos.put(String.valueOf(k), v));
        }
        atributos.put(ATRIBUTO_REFERENCIA, List.of(referenciaId.trim()));
        usuario.put("attributes", atributos);
        guardarUsuario(id, usuario);
        return aDto(usuario(id), rolDe(id));
    }


    private Map<String, Object> usuario(UUID id) {
        return get("/users/" + id, MAPA);
    }

    private void guardarUsuario(UUID id, Map<String, Object> usuario) {
        http.put().uri(urlAdmin + "/users/" + id)
                .headers(h -> h.setBearerAuth(token()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(usuario)
                .retrieve().toBodilessEntity();
    }

    private List<Map<String, Object>> rolesAsignados(UUID id) {
        List<Map<String, Object>> roles = get("/users/" + id + "/role-mappings/realm", LISTA);
        return roles == null ? List.of() : roles;
    }

    private List<Map<String, Object>> rolesSobrantes(UUID id, Rol conservado) {
        return rolesAsignados(id).stream()
                .filter(r -> RolesKeycloak.rolDesdeNombre((String) r.get("name")) != null
                        && !conservado.name().equals(r.get("name")))
                .toList();
    }

    private Rol rolDe(UUID id) {
        List<Rol> roles = rolesAsignados(id).stream()
                .map(r -> RolesKeycloak.rolDesdeNombre((String) r.get("name")))
                .filter(Objects::nonNull)
                .toList();
        return roles.size() == 1 ? roles.get(0) : null;
    }

    private Map<String, Object> representacionRol(Rol rol) {
        try {
            return get("/roles/" + rol.name(), MAPA);
        } catch (HttpClientErrorException.NotFound e) {
            throw new KeycloakNoDisponibleException("El rol " + rol + " no existe en el realm " + kc.realm() + " de Keycloak");
        }
    }

    private void asignarRoles(UUID id, List<Map<String, Object>> roles) {
        http.post().uri(urlAdmin + "/users/" + id + "/role-mappings/realm")
                .headers(h -> h.setBearerAuth(token()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(roles)
                .retrieve().toBodilessEntity();
    }

    private void quitarRoles(UUID id, List<Map<String, Object>> roles) {
        http.method(HttpMethod.DELETE).uri(urlAdmin + "/users/" + id + "/role-mappings/realm")
                .headers(h -> h.setBearerAuth(token()))
                .contentType(MediaType.APPLICATION_JSON)
                .body(roles)
                .retrieve().toBodilessEntity();
    }

    private <T> T get(String path, ParameterizedTypeReference<T> tipo) {
        return http.get().uri(urlAdmin + path).headers(h -> h.setBearerAuth(token())).retrieve().body(tipo);
    }

    private synchronized String token() {
        if (tokenAdmin != null && Instant.now().isBefore(tokenVence)) return tokenAdmin;
        Map<String, Object> respuesta = http.post()
                .uri(kc.urlInterna() + "/realms/" + kc.realm() + "/protocol/openid-connect/token")
                .headers(h -> h.setBasicAuth(kc.clientId(), kc.clientSecret()))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body("grant_type=client_credentials")
                .retrieve().body(MAPA);
        if (respuesta == null || respuesta.get("access_token") == null) {
            throw new KeycloakNoDisponibleException("Keycloak no devolvió un token para la service account");
        }
        long segundos = respuesta.get("expires_in") instanceof Number n ? n.longValue() : 60;
        tokenAdmin = (String) respuesta.get("access_token");
        tokenVence = Instant.now().plusSeconds(Math.max(segundos - 30, 1));
        return tokenAdmin;
    }


    // traduce los errores de Keycloak: 404 -> usuario inexistente, cualquier otro fallo HTTP -> Keycloak no disponible.
    private <T> T llamar(Supplier<T> accion) {
        try {
            return accion.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new UsuarioNotFoundException();
        } catch (RestClientException e) {
            throw new KeycloakNoDisponibleException("No se pudo operar contra Keycloak", e);
        }
    }

    private void ejecutar(Runnable accion) {
        llamar(() -> {
            accion.run();
            return null;
        });
    }

    private static UsuarioResponseDTO aDto(Map<String, Object> u, Rol rol) {
        String nombre = (u.get("firstName") == null ? "" : u.get("firstName") + " ")
                + (u.get("lastName") == null ? "" : u.get("lastName"));
        return new UsuarioResponseDTO(
                UUID.fromString((String) u.get("id")),
                (String) u.get("email"),
                nombre.isBlank() ? null : nombre.trim(),
                rol,
                referenciaDe(u),
                Boolean.TRUE.equals(u.get("enabled")));
    }

    private static UUID referenciaDe(Map<String, Object> u) {
        if (u.get("attributes") instanceof Map<?, ?> atributos
                && atributos.get(ATRIBUTO_REFERENCIA) instanceof List<?> valores
                && !valores.isEmpty() && valores.get(0) != null) {
            try {
                return UUID.fromString(valores.get(0).toString());
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        return null;
    }
}