package com.ddsi.incentivos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Seguridad JWT del servicio de incentivos.
 * <p>
 * {@code seguridad.jwt.habilitada=false} (por defecto) deja todo público para el modo demostración.
 * Con {@code true} los GET siguen siendo públicos, la visibilidad de insignias exige DONANTE/ADMIN y
 * el resto de las escrituras (llamadas internas de donaciones) queda permitido.
 */
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    @Bean
    public SecurityFilterChain cadenaDeSeguridad(HttpSecurity http,
                                                 @Value("${seguridad.jwt.habilitada:false}") boolean habilitada) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        if (!habilitada) {
            http.authorizeHttpRequests(a -> a.anyRequest().permitAll());
            return http.build();
        }

        http.authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/health", "/actuator/**", "/error", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/**").permitAll()
                        // El donante prende/apaga la visibilidad de sus insignias desde su panel.
                        .requestMatchers("/donantes/*/mostrarInsignias").hasAnyRole("DONANTE", "ADMIN")
                        // Altas/bajas enviadas por donaciones (server-to-server, también en tareas asíncronas).
                        .requestMatchers("/donantes/**", "/donaciones/**", "/contactos/**").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(recurso -> recurso.jwt(jwt -> jwt.jwtAuthenticationConverter(new ConvertidorRolKeycloak())));
        return http.build();
    }

    /** realm_access.roles del access token de Keycloak -> ROLE_xxx. */
    static final class ConvertidorRolKeycloak implements Converter<Jwt, AbstractAuthenticationToken> {

        private static final Set<String> ROLES = Set.of("ADMIN", "DONANTE", "ENTIDAD_BENEFICIARIA", "CHOFER");

        @Override
        public AbstractAuthenticationToken convert(Jwt jwt) {
            List<GrantedAuthority> autoridades = new ArrayList<>();
            if (jwt.getClaims().get("realm_access") instanceof Map<?, ?> realm
                    && realm.get("roles") instanceof Iterable<?> roles) {
                for (Object rol : roles) {
                    if (rol != null && ROLES.contains(rol.toString())) {
                        autoridades.add(new SimpleGrantedAuthority("ROLE_" + rol));
                    }
                }
            }
            return new JwtAuthenticationToken(jwt, autoridades, jwt.getSubject());
        }
    }

    @Configuration
    @ConditionalOnProperty(name = "seguridad.jwt.habilitada", havingValue = "true")
    static class DecodificadorJwt {

        @Bean
        public JwtDecoder jwtDecoder(@Value("${seguridad.jwt.url-interna}") String urlInterna,
                                     @Value("${seguridad.jwt.realm}") String realm,
                                     @Value("${seguridad.jwt.url-publica}") String urlPublica) {
            String jwkSetUri = sinBarraFinal(urlInterna) + "/realms/" + realm + "/protocol/openid-connect/certs";
            NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
            decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(sinBarraFinal(urlPublica) + "/realms/" + realm));
            return decoder;
        }

        private static String sinBarraFinal(String url) {
            return url != null && url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        }
    }
}
