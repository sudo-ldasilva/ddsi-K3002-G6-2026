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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Alta de entidades beneficiarias y choferes desde "Registrar usuario" (el alta de donantes está en
 * {@link AdminPanelService#registrarDonante}). Cada alta crea el usuario en autenticación (Keycloak) con su rol:
 * <ul>
 *   <li>Entidad beneficiaria: POST /entidadesBeneficiarias (donaciones) con uno o más representantes + un usuario
 *       ENTIDAD_BENEFICIARIA por representante (su email), todos con el UUID de la entidad como referencia.</li>
 *   <li>Chofer: solo el usuario CHOFER, con el mail del chofer y como referencia la patente del camión (el
 *       identificador del camión en logística). Logística no guarda nada del chofer: se consulta solo para
 *       ofrecer los camiones cargados.</li>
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

    /** Datos del formulario de entidad beneficiaria. emails: el de cada representante (al menos uno). */
    public record AltaEntidad(String razonSocial, String tipo, String telefono, List<String> emails, String calle,
                              String entreCalle1, String entreCalle2, String altura, String departamento, Long ciudad) {
    }

    /**
     * Registra la entidad en el servicio de donaciones con todos sus representantes (contacto MAIL) y crea un usuario
     * ENTIDAD_BENEFICIARIA por representante, todos con el UUID de la entidad como referencia: cada representante
     * ingresa con su propio email y ve la misma entidad.
     * Devuelve un aviso si la entidad quedó registrada pero algún usuario no se pudo crear.
     *
     * @throws IllegalStateException si no hay sesión de administrador (no se registra nada)
     * @throws RestClientException   si donaciones rechaza la entidad o no responde (no se registra nada)
     */
    public Optional<String> registrarEntidad(AltaEntidad alta) {
        String token = token();
        List<String> emails = alta.emails().stream().map(RegistroUsuariosService::normalizarEmail).distinct().toList();
        EntidadBeneficiaria creada = donaciones.crearEntidadBeneficiaria(new EntidadBeneficiariaPedido(
                alta.razonSocial().trim(), alta.tipo().trim(), alta.telefono(),
                new DireccionPedido(alta.calle().trim(), vacioANull(alta.entreCalle1()), vacioANull(alta.entreCalle2()),
                        alta.altura().trim(), vacioANull(alta.departamento()), alta.ciudad()),
                emails.stream().map(email -> new RepresentantePedido(new ContactoPedido(email, "MAIL"))).toList()));
        if (creada == null || creada.id() == null) {
            return Optional.of("La entidad quedó registrada, pero el servicio no devolvió su identificador y no pudimos crear los usuarios de sus representantes.");
        }
        List<String> yaExistentes = new ArrayList<>();
        List<String> sinCrear = new ArrayList<>();
        for (String email : emails) {
            try {
                autenticacion.crearUsuario(new UsuarioPedido(email, alta.razonSocial().trim(), ROL_ENTIDAD, creada.id()), token);
            } catch (RestClientResponseException e) {
                log.warn("No se pudo crear el usuario {} de la entidad {} ({}): {}", email, creada.id(), e.getStatusCode(), e.getResponseBodyAsString());
                (e.getStatusCode().value() == 409 ? yaExistentes : sinCrear).add(email);
            } catch (RestClientException e) {
                log.warn("No se pudo crear el usuario {} de la entidad {}: {}", email, creada.id(), e.getMessage());
                sinCrear.add(email);
            }
        }
        return avisoUsuariosEntidad(yaExistentes, sinCrear);
    }

    /** Aviso para los representantes que quedaron sin usuario nuevo (vacío si se crearon todos). */
    private static Optional<String> avisoUsuariosEntidad(List<String> yaExistentes, List<String> sinCrear) {
        if (yaExistentes.isEmpty() && sinCrear.isEmpty()) return Optional.empty();
        List<String> partes = new ArrayList<>();
        if (!yaExistentes.isEmpty()) {
            partes.add((yaExistentes.size() == 1 ? "ya existe un usuario con el email " : "ya existen usuarios con los emails ")
                    + String.join(", ", yaExistentes) + " (no se creó uno nuevo)");
        }
        if (!sinCrear.isEmpty()) {
            partes.add("no pudimos crear el usuario de " + String.join(", ", sinCrear));
        }
        return Optional.of("La entidad quedó registrada, pero " + String.join("; ", partes) + ".");
    }

    // ---------- Chofer ----------

    /** Datos del formulario de chofer. */
    public record AltaChofer(String nombre, String email, String patente) {
    }

    /** Camiones activos cargados en logística (opciones del formulario), ordenados por patente. */
    public List<CamionApi> camionesRegistrados() {
        return logistica.camiones().stream()
                .filter(c -> c.patente != null && !c.patente.isBlank())
                .sorted(Comparator.comparing(c -> c.patente))
                .toList();
    }

    /**
     * Crea el usuario del chofer (rol CHOFER) y le asocia como referencia la patente del camión.
     * El servicio de autenticación recibe la referencia como UUID al crear el usuario, así que la patente se
     * guarda en un segundo paso (PUT /api/admin/usuarios/{id}/referencia, que acepta texto).
     * Devuelve un aviso si el usuario quedó creado pero no se le pudo asociar el camión.
     *
     * @throws IllegalStateException    si no hay sesión de administrador
     * @throws IllegalArgumentException si el camión no existe o fue dado de baja
     * @throws RestClientException      si logística no responde o autenticación rechaza el usuario
     */
    public Optional<String> registrarChofer(AltaChofer alta) {
        String token = token();
        String email = normalizarEmail(alta.email());
        String patente = normalizarPatente(alta.patente());
        CamionApi camion = logistica.camiones().stream()
                .filter(c -> patente.equals(normalizarPatente(c.patente)))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("El camión " + patente + " no existe o fue dado de baja."));

        UUID idUsuario = autenticacion.crearUsuario(new UsuarioPedido(email, alta.nombre().trim(), ROL_CHOFER, null), token);
        String sinCamion = "El usuario del chofer quedó creado, pero no pudimos asociarle el camión " + camion.patente
                + ": hasta que se lo asocien no va a ver sus rutas.";
        if (idUsuario == null) {
            log.warn("Autenticación no devolvió el id del usuario chofer {}", email);
            return Optional.of(sinCamion);
        }
        try {
            autenticacion.asignarReferencia(idUsuario, camion.patente, token);
            return Optional.empty();
        } catch (RestClientException e) {
            log.warn("No se pudo asociar el camión {} al usuario chofer {}: {}", camion.patente, idUsuario, e.getMessage());
            return Optional.of(sinCamion);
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
