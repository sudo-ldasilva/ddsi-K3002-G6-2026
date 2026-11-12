package com.ddsi.frontend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Seguridad del frontend.
 * - frontend.login.habilitado=true: inicio de sesión con el servicio de autenticación (OIDC, Google vía Keycloak).
 *   El token trae "roles" (ADMIN, DONANTE, REPRESENTANTE) y "referencia_id" (UUID del donante o de la entidad).
 *   Cada panel exige su rol.
 * - false (modo demostración): todo es público y los paneles usan los usuarios de frontend.demo.*.
 */
@Configuration
public class SeguridadConfig {

    public static final String REGISTRO = "donatrack";

    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http,
                                                 @Value("${frontend.login.habilitado:false}") boolean loginHabilitado,
                                                 @Value("${servicios.autenticacion.direccion}") String urlAutenticacion) throws Exception {
        // El panel marca notificaciones leídas con fetch (sin formulario).
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/panel/notificaciones"));
        // Genera el token CSRF al empezar el pedido: si se genera recién al dibujar un formulario,
        // la respuesta ya empezó a enviarse y no se puede crear la sesión que lo guarda.
        http.addFilterAfter(new org.springframework.web.filter.OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(jakarta.servlet.http.HttpServletRequest request,
                                            jakarta.servlet.http.HttpServletResponse response,
                                            jakarta.servlet.FilterChain chain) throws java.io.IOException, jakarta.servlet.ServletException {
                Object token = request.getAttribute(org.springframework.security.web.csrf.CsrfToken.class.getName());
                if (token instanceof org.springframework.security.web.csrf.CsrfToken csrf) csrf.getToken();
                chain.doFilter(request, response);
            }
        }, org.springframework.security.web.csrf.CsrfFilter.class);

        if (!loginHabilitado) {
            http.authorizeHttpRequests(a -> a.anyRequest().permitAll())
                    .logout(l -> l.logoutUrl("/cerrar-sesion").logoutSuccessUrl("/"));
            return http.build();
        }

        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/donante/**").hasRole("DONANTE")
                        .requestMatchers("/entidad/**").hasRole("REPRESENTANTE")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/chofer/**").hasRole("CHOFER")
                        .requestMatchers("/panel/**").authenticated()
                        .anyRequest().permitAll())
                .oauth2Login(o -> o
                        .loginPage("/iniciar-sesion")
                        .userInfoEndpoint(u -> u.oidcUserService(usuarioConRoles()))
                        .successHandler(redirigirSegunRol())
                        .failureUrl("/iniciar-sesion?error"))
                // Cierra la sesión del frontend y después la del servicio de autenticación (y de Keycloak).
                .logout(l -> l.logoutUrl("/cerrar-sesion").logoutSuccessUrl(urlAutenticacion + "/salir"))
                .exceptionHandling(e -> e.accessDeniedPage("/acceso-denegado"));
        return http.build();
    }

    /** Convierte el claim "roles" del token en permisos ROLE_xxx. */
    private OAuth2UserService<OidcUserRequest, OidcUser> usuarioConRoles() {
        OidcUserService delegado = new OidcUserService();
        return pedido -> {
            OidcUser usuario = delegado.loadUser(pedido);
            Set<GrantedAuthority> permisos = new HashSet<>(usuario.getAuthorities());
            List<String> roles = usuario.getClaimAsStringList("roles");
            if (roles != null) roles.forEach(r -> permisos.add(new SimpleGrantedAuthority("ROLE_" + r)));
            return new DefaultOidcUser(permisos, usuario.getIdToken(), usuario.getUserInfo(), "sub");
        };
    }

    /** Después de ingresar, cada rol va a su página principal. */
    private AuthenticationSuccessHandler redirigirSegunRol() {
        return (request, response, autenticacion) -> {
            Set<String> roles = new HashSet<>();
            autenticacion.getAuthorities().forEach(a -> roles.add(a.getAuthority()));
            String destino = roles.contains("ROLE_ADMIN") ? "/admin/deposito"
                    : roles.contains("ROLE_REPRESENTANTE") ? "/entidad/mis-necesidades"
                    : roles.contains("ROLE_DONANTE") ? "/donante/mis-donaciones"
                    : roles.contains("ROLE_CHOFER") ? "/chofer/mis-rutas"
                    : "/acceso-denegado";
            response.sendRedirect(request.getContextPath() + destino);
        };
    }
}
