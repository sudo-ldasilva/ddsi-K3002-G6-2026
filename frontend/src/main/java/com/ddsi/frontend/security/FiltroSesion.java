package com.ddsi.frontend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Toma la sesión guardada por {@link SesionFrontend} y la publica como autenticación de Spring Security,
 * para que los guards por rol ({@code /donante/**}, {@code /entidad/**}, ...) sigan funcionando sin OAuth2 client.
 */
@Component
public class FiltroSesion extends OncePerRequestFilter {

    private final SesionFrontend sesiones;

    public FiltroSesion(SesionFrontend sesiones) {
        this.sesiones = sesiones;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        SesionUsuario sesion = sesiones.isLoginHabilitado() ? sesiones.leer(request.getSession(false)) : null;
        if (sesion != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            var autenticacion = new UsernamePasswordAuthenticationToken(
                    sesion,
                    sesion.accessToken(),
                    List.of(new SimpleGrantedAuthority("ROLE_" + sesion.rol())));
            SecurityContextHolder.getContext().setAuthentication(autenticacion);
        }
        chain.doFilter(request, response);
    }
}
