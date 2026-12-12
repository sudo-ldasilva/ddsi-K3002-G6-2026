package com.ddsi.frontend.service;

import com.ddsi.frontend.client.AutenticacionClient;
import com.ddsi.frontend.client.AutenticacionClient.UsuarioPedido;
import com.ddsi.frontend.client.DonacionesApiDTOs.ContactoPedido;
import com.ddsi.frontend.client.DonacionesApiDTOs.DireccionPedido;
import com.ddsi.frontend.client.DonacionesApiDTOs.EntidadBeneficiaria;
import com.ddsi.frontend.client.DonacionesApiDTOs.EntidadBeneficiariaPedido;
import com.ddsi.frontend.client.DonacionesApiDTOs.RepresentantePedido;
import com.ddsi.frontend.client.DonacionesClient;
import com.ddsi.frontend.client.LogisticaClient;
import com.ddsi.frontend.client.LogisticaClient.CamionApi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Alta de entidades beneficiarias y choferes desde "Registrar usuario" (el alta de donantes está en
 * {@link AdminPanelService#registrarDonante}). Cada alta registra el objeto en su servicio y crea el usuario
 * en autenticación (Keycloak) con el rol que corresponde:
 * <ul>
 *   <li>Entidad beneficiaria: POST /entidadesBeneficiarias (donaciones) + usuario ENTIDAD_BENEFICIARIA cuya
 *       referencia es el UUID de la entidad. El email es el del representante.</li>
 *   <li>Chofer: asigna su mail al camión (logística) + usuario CHOFER cuya referencia es la patente.</li>
 * </ul>
 */
@Service
public class RegistroUsuariosService {

    private static final Logger log = LoggerFactory.getLogger(RegistroUsuariosService.class);

    public static final String ROL_ENTIDAD = "ENTIDAD_BENEFICIARIA";
    public static final String ROL_CHOFER = "CHOFER";

    /** Mensaje cuando no hay token del administrador para llamar a la API de usuarios. */
    public static final String SIN_SESION = "Tu sesión venció: volvé a iniciar sesión para registrar usuarios.";

    private final DonacionesClient donaciones;
    private final LogisticaClient logistica;
    private final AutenticacionClient autenticacion;
    private final UsuarioActual usuarioActual;

    public RegistroUsuariosService(DonacionesClient donaciones, LogisticaClient logistica,
                                   AutenticacionClient autenticacion, UsuarioActual usuarioActual) {
        this.donaciones = donaciones;
        this.logistica = logistica;
        this.autenticacion = autenticacion;
        this.usuarioActual = usuarioActual;
    }

    // ---------- Entidad beneficiaria ----------

    /** Datos del formulario de entidad beneficiaria. */
    public record AltaEntidad(String razonSocial, String tipo, String telefono, String email, String calle,
                              String entreCalle1, String entreCalle2, String altura, String departamento, Long ciudad) {
    }

    /**
     * Registra la entidad en el servicio de donaciones (con su representante, contacto MAIL) y crea su usuario.
     * Devuelve un aviso si la entidad quedó registrada pero el usuario no se pudo crear.
     *
     * @throws IllegalStateException si no hay sesión de administrador (no se registra nada)
     * @throws RestClientException   si donaciones rechaza la entidad o no responde (no se registra nada)
     */
    public Optional<String> registrarEntidad(AltaEntidad alta) {
        String token = token();
        String email = normalizarEmail(alta.email());
        EntidadBeneficiaria creada = donaciones.crearEntidadBeneficiaria(new EntidadBeneficiariaPedido(
                alta.razonSocial().trim(), alta.tipo().trim(), alta.telefono(),
                new DireccionPedido(alta.calle().trim(), vacioANull(alta.entreCalle1()), vacioANull(alta.entreCalle2()),
                        alta.altura().trim(), vacioANull(alta.departamento()), alta.ciudad()),
                List.of(new RepresentantePedido(new ContactoPedido(email, "MAIL")))));
        if (creada == null || creada.id() == null) {
            return Optional.of("La entidad quedó registrada, pero el servicio no devolvió su identificador y no pudimos crear su usuario.");
        }
        try {
            autenticacion.crearUsuario(new UsuarioPedido(email, alta.razonSocial().trim(), ROL_ENTIDAD, creada.id().toString()), token);
            return Optional.empty();
        } catch (RestClientResponseException e) {
            log.warn("No se pudo crear el usuario de la entidad {} ({}): {}", creada.id(), e.getStatusCode(), e.getResponseBodyAsString());
            return Optional.of(e.getStatusCode().value() == 409
                    ? "La entidad quedó registrada, pero ya existe un usuario con ese email: no se creó uno nuevo."
                    : "La entidad quedó registrada, pero no pudimos crear su usuario para ingresar.");
        } catch (RestClientException e) {
            log.warn("No se pudo crear el usuario de la entidad {}: {}", creada.id(), e.getMessage());
            return Optional.of("La entidad quedó registrada, pero no pudimos crear su usuario: el servicio de autenticación no respondió.");
        }
    }

    // ---------- Chofer ----------

    /** Datos del formulario de chofer. */
    public record AltaChofer(String nombre, String email, String patente) {
    }

    /**
     * Camiones activos que todavía no tienen chofer (opciones del formulario), ordenados por patente.
     * Además del mail en logística, deja afuera las patentes que ya son referencia de un usuario CHOFER activo:
     * los choferes creados antes de que el camión guardara el mail no lo tienen cargado.
     * Si autenticación no responde, filtra solo por el mail (el alta vuelve a controlarlo).
     */
    public List<CamionApi> camionesSinChofer() {
        Set<String> conUsuario;
        try {
            conUsuario = patentesConUsuarioChofer(token());
        } catch (IllegalStateException | RestClientException e) {
            log.warn("No se pudieron consultar los usuarios chofer: {}", e.getMessage());
            conUsuario = Set.of();
        }
        Set<String> ocupadas = conUsuario;
        return logistica.camiones().stream()
                .filter(c -> c.patente != null && !c.tieneChofer() && !ocupadas.contains(normalizarPatente(c.patente)))
                .sorted(Comparator.comparing(c -> c.patente))
                .toList();
    }

    /** Patentes (normalizadas) que son referencia de un usuario CHOFER activo en autenticación. */
    private Set<String> patentesConUsuarioChofer(String token) {
        return autenticacion.listarUsuarios(token).stream()
                .filter(u -> u.activo() && ROL_CHOFER.equals(u.rol()) && u.referenciaId() != null)
                .map(u -> normalizarPatente(u.referenciaId()))
                .collect(Collectors.toSet());
    }

    /**
     * Asigna el mail del chofer al camión y crea su usuario (rol CHOFER, referencia = patente).
     * Si el usuario no se puede crear, el camión vuelve a quedar sin chofer.
     *
     * @throws IllegalStateException    si no hay sesión de administrador
     * @throws IllegalArgumentException si el camión no existe, está dado de baja o ya tiene chofer
     * @throws RestClientException      si logística o autenticación rechazan el alta o no responden
     */
    public void registrarChofer(AltaChofer alta) {
        String token = token();
        String email = normalizarEmail(alta.email());
        String patente = normalizarPatente(alta.patente());
        CamionApi camion = logistica.camiones().stream()
                .filter(c -> patente.equals(normalizarPatente(c.patente)))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El camión " + patente + " no existe o fue dado de baja."));
        if (camion.tieneChofer() || patentesConUsuarioChofer(token).contains(patente)) {
            throw new IllegalArgumentException("El camión " + patente + " ya tiene un chofer asignado.");
        }
        logistica.asignarChofer(camion.patente, email);
        try {
            autenticacion.crearUsuario(new UsuarioPedido(email, alta.nombre().trim(), ROL_CHOFER, camion.patente), token);
        } catch (RestClientException e) {
            liberarCamion(camion.patente);
            throw e;
        }
    }

    /** Deshace la asignación del camión cuando no se pudo crear el usuario del chofer. */
    private void liberarCamion(String patente) {
        try {
            logistica.asignarChofer(patente, null);
        } catch (RestClientException e) {
            log.error("El camión {} quedó con un chofer sin usuario: no se pudo deshacer la asignación ({})", patente, e.getMessage());
        }
    }

    // ---------- Auxiliares ----------

    private String token() {
        return usuarioActual.tokenDeAcceso().orElseThrow(() -> new IllegalStateException(SIN_SESION));
    }

    static String normalizarEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    static String normalizarPatente(String patente) {
        return patente == null ? "" : patente.replace(" ", "").toUpperCase(Locale.ROOT);
    }

    private static String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
