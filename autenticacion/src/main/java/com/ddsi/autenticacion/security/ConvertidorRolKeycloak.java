package com.ddsi.autenticacion.security;

import com.ddsi.autenticacion.domain.RolesKeycloak;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;

/**
 * realm_access.roles del access token de Keycloak -> ROLE_xxx.
 * Si el token no tiene exactamente un rol del sistema no recibe ninguna autoridad
 * (queda autenticado pero sin acceso a endpoints con rol).
 */
public class ConvertidorRolKeycloak implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        List<GrantedAuthority> autoridades = RolesKeycloak.rolesDelSistema(jwt.getClaims()).stream()
                .<GrantedAuthority>map(rol -> new SimpleGrantedAuthority("ROLE_" + rol.name()))
                .toList();
        if (autoridades.size() != 1) autoridades = List.of();
        return new JwtAuthenticationToken(jwt, autoridades, jwt.getSubject());
    }
}
