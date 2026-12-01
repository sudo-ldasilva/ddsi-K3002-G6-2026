package com.ddsi.frontend.config;

import com.ddsi.frontend.security.FiltroSesion;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Seguridad del frontend.
 * - frontend.login.habilitado=true: el ingreso se hace en el servicio de autenticación (OIDC con Keycloak).
 *   Al volver a /auth/callback el frontend guarda la sesión (token + rol) y la publica como autenticación
 *   de Spring Security. Cada panel exige su rol.
 * - false (modo demostración): todo es público y los paneles usan los usuarios de frontend.demo.*.
 */
@Configuration
public class SeguridadConfig {

    /** El filtro se usa sólo dentro de la cadena de seguridad, no como filtro de servlet. */
    @Bean
    public FilterRegistrationBean<FiltroSesion> registroFiltroSesion(FiltroSesion filtro) {
        FilterRegistrationBean<FiltroSesion> registro = new FilterRegistrationBean<>(filtro);
        registro.setEnabled(false);
        return registro;
    }

    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http,
                                                 @Value("${frontend.login.habilitado:false}") boolean loginHabilitado,
                                                 @Value("${servicios.autenticacion.direccion}") String urlAutenticacion,
                                                 FiltroSesion filtroSesion) throws Exception {
        // El panel marca notificaciones leídas con fetch (sin formulario).
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/panel/notificaciones"));
        // Genera el token CSRF al empezar el pedido: si se genera recién al dibujar un formulario,
        // la respuesta ya empezó a enviarse y no se puede crear la sesión que lo guarda.
        http.addFilterAfter(new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                    throws IOException, ServletException {
                Object token = request.getAttribute(CsrfToken.class.getName());
                if (token instanceof CsrfToken csrf) csrf.getToken();
                chain.doFilter(request, response);
            }
        }, CsrfFilter.class);
        // Publica la sesión guardada por /auth/callback como autenticación (roles incluidos).
        http.addFilterBefore(filtroSesion, AnonymousAuthenticationFilter.class);

        if (!loginHabilitado) {
            http.authorizeHttpRequests(a -> a.anyRequest().permitAll())
                    .logout(l -> l.logoutUrl("/cerrar-sesion").logoutSuccessUrl("/"));
            return http.build();
        }

        http.authorizeHttpRequests(a -> a
                        .requestMatchers("/donante/**").hasRole("DONANTE")
                        .requestMatchers("/entidad/**").hasRole("ENTIDAD_BENEFICIARIA")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/chofer/**").hasRole("CHOFER")
                        .requestMatchers("/panel/**").authenticated()
                        .anyRequest().permitAll())
                // Cierra la sesión del frontend y después la del servicio de autenticación (y de Keycloak).
                .logout(l -> l.logoutUrl("/cerrar-sesion").logoutSuccessUrl(sinBarraFinal(urlAutenticacion) + "/salir"))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((request, response, excepcion) ->
                                response.sendRedirect(request.getContextPath() + "/iniciar-sesion"))
                        .accessDeniedPage("/acceso-denegado"));
        return http.build();
    }

    private static String sinBarraFinal(String url) {
        if (url == null || url.isBlank()) return "";
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
