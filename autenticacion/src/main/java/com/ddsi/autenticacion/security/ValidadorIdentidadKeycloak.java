package com.ddsi.autenticacion.security;

import com.ddsi.autenticacion.config.PropiedadesAutorizacion;
import com.ddsi.autenticacion.domain.CatalogoRechazos;
import com.ddsi.autenticacion.domain.MotivoRechazo;
import com.ddsi.autenticacion.domain.Rol;
import com.ddsi.autenticacion.domain.RolesKeycloak;
import com.ddsi.autenticacion.errors.IngresoRechazadoException;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ValidadorIdentidadKeycloak implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private final OidcUserService delegado = new OidcUserService();
    private final JwtDecoder decodificador;
    private final List<String> proveedoresPermitidos;

    public ValidadorIdentidadKeycloak(JwtDecoder decodificador, PropiedadesAutorizacion props) {
        this.decodificador = decodificador;
        this.proveedoresPermitidos = props.keycloak().proveedoresPermitidos();
    }

    @Override
    public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
        OidcUser usuarioKeycloak = delegado.loadUser(request);

        try {
            validarEmail(usuarioKeycloak);
            validarProveedor(usuarioKeycloak.getClaimAsString("identity_provider"));
            Rol rol = RolesKeycloak.rolUnico(claimsDelAccessToken(request));
            return new UsuarioAutenticado(rol, usuarioKeycloak.getIdToken(), usuarioKeycloak.getUserInfo());
        } catch (IngresoRechazadoException e) {
            OAuth2Error error = new OAuth2Error(
                    CatalogoRechazos.codigoDe(e.getMotivo()), CatalogoRechazos.descripcionDe(e.getMotivo()), null);
            throw new OAuth2AuthenticationException(error, error.toString(), e);
        }
    }

    private static void validarEmail(OidcUser usuario) {
        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new IngresoRechazadoException(MotivoRechazo.EMAIL_NO_INFORMADO);
        }
        if (!Boolean.TRUE.equals(usuario.getEmailVerified())) {
            throw new IngresoRechazadoException(MotivoRechazo.EMAIL_NO_VERIFICADO);
        }
    }

    private void validarProveedor(String proveedor) {
        if (proveedoresPermitidos.isEmpty()) return;
        boolean permitido = proveedor != null
                && proveedoresPermitidos.stream().anyMatch(p -> p.equalsIgnoreCase(proveedor));
        if (!permitido) throw new IngresoRechazadoException(MotivoRechazo.PROVEEDOR_NO_PERMITIDO);
    }

    private java.util.Map<String, Object> claimsDelAccessToken(OidcUserRequest request) {
        try {
            Jwt jwt = decodificador.decode(request.getAccessToken().getTokenValue());
            return jwt.getClaims();
        } catch (JwtException e) {
            OAuth2Error error = new OAuth2Error("token_invalido", "No se pudo validar el token de Keycloak", null);
            throw new OAuth2AuthenticationException(error, error.toString(), e);
        }
    }
}