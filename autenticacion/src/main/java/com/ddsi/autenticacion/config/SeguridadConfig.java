package com.ddsi.autenticacion.config;

import com.ddsi.autenticacion.security.ValidadorIdentidadKeycloak;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestCustomizers;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * Tres cadenas de filtros:
 * 1) Endpoints del servidor de autorización (/oauth2/authorize, /oauth2/token, /oauth2/jwks, OIDC).
 * 2) API REST propia (/api/**), protegida con los JWT que emite este mismo servicio.
 * 3) Login: no hay formulario ni registro; se delega en Keycloak con Social Login de Google.
 */
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain cadenaServidorAutorizacion(HttpSecurity http, PropiedadesAutorizacion props) throws Exception {
        http
            .oauth2AuthorizationServer(servidor -> {
                http.securityMatcher(servidor.getEndpointsMatcher());
                servidor.oidc(Customizer.withDefaults()); // id_token, userinfo, discovery, logout OIDC
            })
            .authorizeHttpRequests(autorizacion -> autorizacion.anyRequest().authenticated())
            // Sin sesión: el navegador va directo al login con Keycloak
            .exceptionHandling(excepciones -> excepciones.defaultAuthenticationEntryPointFor(
                    new LoginUrlAuthenticationEntryPoint(urlLoginKeycloak(props)),
                    new MediaTypeRequestMatcher(MediaType.TEXT_HTML)))
            // Acepta access tokens en /userinfo
            .oauth2ResourceServer(recurso -> recurso.jwt(Customizer.withDefaults()));
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain cadenaApi(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**")
            .authorizeHttpRequests(autorizacion -> autorizacion
                    .requestMatchers("/api/admin/**").hasRole("ADMIN")
                    .anyRequest().authenticated())
            .oauth2ResourceServer(recurso -> recurso.jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorRoles())))
            .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    @Order(3)
    public SecurityFilterChain cadenaLogin(HttpSecurity http,
                                           ClientRegistrationRepository clientes,
                                           ValidadorIdentidadKeycloak validador,
                                           PropiedadesAutorizacion props) throws Exception {
        http
            .authorizeHttpRequests(autorizacion -> autorizacion
                    .requestMatchers("/health", "/acceso-denegado", "/salir", "/error",
                            "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                    .anyRequest().authenticated())
            .oauth2Login(login -> login
                    .loginPage(urlLoginKeycloak(props)) // sin pantalla de login propia
                    .authorizationEndpoint(endpoint -> endpoint
                            .authorizationRequestResolver(resolverConHintGoogle(clientes, props)))
                    .userInfoEndpoint(userInfo -> userInfo.oidcUserService(validador))
                    .failureHandler(manejadorRechazo()));
        return http.build();
    }

    private static String urlLoginKeycloak(PropiedadesAutorizacion props) {
        return "/oauth2/authorization/" + props.keycloak().registrationId();
    }

    /** Agrega PKCE y kc_idp_hint=google para que Keycloak vaya directo a Google. */
    private static OAuth2AuthorizationRequestResolver resolverConHintGoogle(ClientRegistrationRepository clientes,
                                                                           PropiedadesAutorizacion props) {
        DefaultOAuth2AuthorizationRequestResolver resolver =
                new DefaultOAuth2AuthorizationRequestResolver(clientes, "/oauth2/authorization");
        String hint = props.keycloak().idpHint();
        Consumer<OAuth2AuthorizationRequest.Builder> pkce = OAuth2AuthorizationRequestCustomizers.withPkce();
        resolver.setAuthorizationRequestCustomizer(pkce.andThen(builder -> {
            if (hint != null && !hint.isBlank()) {
                builder.additionalParameters(parametros -> parametros.put("kc_idp_hint", hint));
            }
        }));
        return resolver;
    }

    /** Si el usuario no pasa la comparación con nuestros registros, muestra el motivo. */
    private static AuthenticationFailureHandler manejadorRechazo() {
        return (request, response, excepcion) -> {
            String motivo = excepcion instanceof OAuth2AuthenticationException oauth
                    ? oauth.getError().getErrorCode()
                    : "error_autenticacion";
            response.sendRedirect(request.getContextPath() + "/acceso-denegado?motivo="
                    + URLEncoder.encode(motivo, StandardCharsets.UTF_8));
        };
    }

    /** claim "roles" del JWT -> ROLE_xxx */
    private static JwtAuthenticationConverter convertidorRoles() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(roles);
        return convertidor;
    }
}
