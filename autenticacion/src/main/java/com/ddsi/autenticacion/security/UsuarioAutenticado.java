package com.ddsi.autenticacion.security;

import com.ddsi.autenticacion.domain.Rol;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

import java.util.List;


public class UsuarioAutenticado extends DefaultOidcUser {

    private final Rol rol;

    public UsuarioAutenticado(Rol rol, OidcIdToken idToken, OidcUserInfo userInfo) {
        super(List.of(new SimpleGrantedAuthority("ROLE_" + rol.name())), idToken, userInfo, IdTokenClaimNames.SUB);
        this.rol = rol;
    }

    public Rol getRol() {
        return rol;
    }
}
