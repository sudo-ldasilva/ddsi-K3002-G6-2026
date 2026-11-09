package com.ddsi.autenticacion.security;

import com.ddsi.autenticacion.domain.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Usuario ya validado contra nuestros registros. Conserva el id_token de Keycloak (para el logout)
 * y expone como nombre el id interno, que pasa a ser el "sub" de los tokens que emitimos.
 */
public class UsuarioAutenticado extends DefaultOidcUser {

    private final UUID usuarioId;

    public UsuarioAutenticado(Usuario usuario, OidcIdToken idTokenKeycloak, OidcUserInfo userInfo) {
        super(autoridades(usuario), idTokenKeycloak, userInfo, IdTokenClaimNames.SUB);
        this.usuarioId = usuario.getId();
    }

    @Override
    public String getName() {
        return usuarioId.toString();
    }

    public UUID getUsuarioId() {
        return usuarioId;
    }

    private static Set<GrantedAuthority> autoridades(Usuario usuario) {
        return usuario.getRoles().stream()
                .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.name()))
                .collect(Collectors.toSet());
    }
}
