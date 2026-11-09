package com.ddsi.autenticacion.security;

import com.ddsi.autenticacion.domain.Rol;
import com.ddsi.autenticacion.domain.Usuario;
import com.ddsi.autenticacion.errors.UsuarioDeshabilitadoException;
import com.ddsi.autenticacion.errors.UsuarioNotFoundException;
import com.ddsi.autenticacion.service.GestorUsuarios;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Agrega a los tokens los datos de NUESTRO registro (roles, email, referencia al donante/entidad).
 * Se consulta la base en cada emisión (también en el refresh): si el admin deshabilita a alguien,
 * deja de obtener tokens nuevos.
 */
@Component
public class PersonalizadorTokens implements OAuth2TokenCustomizer<JwtEncodingContext> {

    public static final String ROL_SERVICIO = "SERVICIO";

    private final GestorUsuarios gestorUsuarios;

    public PersonalizadorTokens(GestorUsuarios gestorUsuarios) {
        this.gestorUsuarios = gestorUsuarios;
    }

    @Override
    public void customize(JwtEncodingContext contexto) {
        boolean esAccessToken = OAuth2TokenType.ACCESS_TOKEN.equals(contexto.getTokenType());
        boolean esIdToken = OidcParameterNames.ID_TOKEN.equals(contexto.getTokenType().getValue());
        if (!esAccessToken && !esIdToken) return;

        // Token servicio a servicio
        if (AuthorizationGrantType.CLIENT_CREDENTIALS.equals(contexto.getAuthorizationGrantType())) {
            contexto.getClaims().claim("roles", List.of(ROL_SERVICIO));
            return;
        }

        Authentication autenticacion = contexto.getPrincipal();
        if (!(autenticacion.getPrincipal() instanceof UsuarioAutenticado autenticado)) return;

        Usuario usuario = usuarioVigente(autenticado);
        JwtClaimsSet.Builder claims = contexto.getClaims();
        claims.claim("email", usuario.getEmail());
        claims.claim("roles", usuario.getRoles().stream().map(Rol::name).sorted().toList());
        if (usuario.getNombre() != null) {
            claims.claim("nombre", usuario.getNombre());
            if (esIdToken) claims.claim("name", usuario.getNombre());
        }
        if (usuario.getReferenciaId() != null) {
            claims.claim("referencia_id", usuario.getReferenciaId().toString());
        }
    }

    private Usuario usuarioVigente(UsuarioAutenticado autenticado) {
        try {
            return gestorUsuarios.buscarActivo(autenticado.getUsuarioId());
        } catch (UsuarioNotFoundException | UsuarioDeshabilitadoException e) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error(OAuth2ErrorCodes.INVALID_GRANT, "El usuario ya no está habilitado", null));
        }
    }
}
