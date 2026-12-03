package com.ddsi.autenticacion.config;

import com.ddsi.autenticacion.security.ConvertidorRolKeycloak;
import com.ddsi.autenticacion.security.ValidadorIdentidadKeycloak;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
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
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Consumer;


@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain cadenaApi(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers(HttpMethod.OPTIONS, "/api/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(recurso -> recurso.jwt(jwt -> jwt.jwtAuthenticationConverter(new ConvertidorRolKeycloak())))
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain cadenaLogin(HttpSecurity http,
                                           ClientRegistrationRepository clientes,
                                           ValidadorIdentidadKeycloak validador,
                                           PropiedadesAutorizacion props) throws Exception {
        RequestMatcher esSesion = request -> request.getRequestURI().equals(request.getContextPath() + "/sesion");
        http
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers("/health", "/actuator/**", "/acceso-denegado", "/salir", "/error",
                                "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated())
                // Un fetch a /sesion sin sesión recibe 401 en lugar de ser redirigido a Keycloak
                .exceptionHandling(excepciones -> excepciones.defaultAuthenticationEntryPointFor(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED), esSesion))
                .oauth2Login(login -> login
                        .loginPage(urlLogin(props)) // sin pantalla de login propia
                        .authorizationEndpoint(endpoint -> endpoint
                                .authorizationRequestResolver(resolverConHint(clientes, props)))
                        .userInfoEndpoint(userInfo -> userInfo.oidcUserService(validador))
                        // El frontend guarda la sesión en /auth/callback consultando GET /sesion.
                        .defaultSuccessUrl(urlFrontendCallback(props), true)
                        .failureHandler(manejadorRechazo()));
        return http.build();
    }

    /** El frontend (otro origen) consulta /sesion y la API con cookie de sesión o Bearer token. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(PropiedadesAutorizacion props) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of(props.frontendUrl()));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("*"));
        cors.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", cors);
        return fuente;
    }

    private static String urlLogin(PropiedadesAutorizacion props) {
        return "/oauth2/authorization/" + props.keycloak().registrationId();
    }

    /** Página del frontend que recibe la vuelta del login y guarda la sesión. */
    private static String urlFrontendCallback(PropiedadesAutorizacion props) {
        String base = props.frontendUrl();
        if (base != null && base.endsWith("/")) base = base.substring(0, base.length() - 1);
        return base + "/auth/callback";
    }

    /** Agrega PKCE y, si está configurado, kc_idp_hint para que Keycloak vaya directo al proveedor (Google). */
    private static OAuth2AuthorizationRequestResolver resolverConHint(ClientRegistrationRepository clientes,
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

    /** Si el usuario no pasa las validaciones, muestra el motivo. */
    private static AuthenticationFailureHandler manejadorRechazo() {
        return (request, response, excepcion) -> {
            String motivo = excepcion instanceof OAuth2AuthenticationException oauth
                    ? oauth.getError().getErrorCode()
                    : "error_autenticacion";
            response.sendRedirect(request.getContextPath() + "/acceso-denegado?motivo="
                    + URLEncoder.encode(motivo, StandardCharsets.UTF_8));
        };
    }
}