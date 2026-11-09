package com.ddsi.autenticacion.security;

import com.ddsi.autenticacion.domain.DatosIdentidadKeycloak;
import com.ddsi.autenticacion.domain.Usuario;
import com.ddsi.autenticacion.errors.IngresoRechazadoException;
import com.ddsi.autenticacion.service.GestorUsuarios;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

/**
 * Se ejecuta cuando Keycloak devuelve al usuario: toma los datos que nos dio Keycloak
 * y los compara contra los registros propios. Si no coinciden, el ingreso se rechaza.
 */
@Component
public class ValidadorIdentidadKeycloak implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private static final Logger log = LoggerFactory.getLogger(ValidadorIdentidadKeycloak.class);

    private final OidcUserService delegado = new OidcUserService();
    private final GestorUsuarios gestorUsuarios;

    public ValidadorIdentidadKeycloak(GestorUsuarios gestorUsuarios) {
        this.gestorUsuarios = gestorUsuarios;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
        OidcUser usuarioKeycloak = delegado.loadUser(request);

        DatosIdentidadKeycloak datos = new DatosIdentidadKeycloak(
                usuarioKeycloak.getSubject(),
                usuarioKeycloak.getEmail(),
                Boolean.TRUE.equals(usuarioKeycloak.getEmailVerified()),
                usuarioKeycloak.getClaimAsString("identity_provider"),
                usuarioKeycloak.getFullName());

        try {
            Usuario usuario = gestorUsuarios.registrarIngreso(datos);
            log.info("Ingreso aceptado: {} ({})", usuario.getEmail(), usuario.getRoles());
            return new UsuarioAutenticado(usuario, usuarioKeycloak.getIdToken(), usuarioKeycloak.getUserInfo());
        } catch (IngresoRechazadoException e) {
            log.warn("Ingreso rechazado para {}: {}", datos.email(), e.getMotivo().getCodigo());
            OAuth2Error error = new OAuth2Error(e.getMotivo().getCodigo(), e.getMotivo().getDescripcion(), null);
            throw new OAuth2AuthenticationException(error, error.toString(), e);
        }
    }
}
