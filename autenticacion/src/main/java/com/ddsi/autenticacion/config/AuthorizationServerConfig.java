package com.ddsi.autenticacion.config;

import com.ddsi.autenticacion.domain.Role;
import com.ddsi.autenticacion.domain.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.time.Duration;
import java.util.UUID;

@Configuration
public class AuthorizationServerConfig {

    @Bean
    AuthorizationServerSettings authorizationServerSettings(@Value("${app.issuer}") String issuer) {
        return AuthorizationServerSettings.builder().issuer(issuer).build();
    }

    /**
     * Clientes OAuth2 registrados (fijos, definidos en código):
     *  - frontend: login de usuarios (authorization_code + refresh_token)
     *  - donaciones / incentivos / autenticacion: llamadas servicio a servicio (client_credentials)
     */
    @Bean
    RegisteredClientRepository registeredClientRepository(
            PasswordEncoder encoder,
            @Value("${app.frontend-url}") String frontendUrl,
            @Value("${app.clients.frontend-secret}") String frontendSecret,
            @Value("${app.clients.donaciones-secret}") String donacionesSecret,
            @Value("${app.clients.incentivos-secret}") String incentivosSecret,
            @Value("${app.clients.autenticacion-secret}") String autenticacionSecret) {

        RegisteredClient frontend = RegisteredClient.withId("frontend")
                .clientId("frontend")
                .clientSecret(encoder.encode(frontendSecret))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri(frontendUrl + "/login/oauth2/code/frontend")
                .postLogoutRedirectUri(frontendUrl + "/")
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                .scope(OidcScopes.EMAIL)
                // Cliente propio (first-party): no hace falta pantalla de consentimiento
                .clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofMinutes(15))
                        .refreshTokenTimeToLive(Duration.ofHours(8))
                        .build())
                .build();

        return new InMemoryRegisteredClientRepository(
                frontend,
                machineClient("donaciones", encoder.encode(donacionesSecret),
                        "notificaciones.enviar", "incentivos.sincronizar"),
                machineClient("incentivos", encoder.encode(incentivosSecret),
                        "notificaciones.enviar"),
                machineClient("autenticacion", encoder.encode(autenticacionSecret),
                        "notificaciones.enviar"));
    }

    private static RegisteredClient machineClient(String id, String encodedSecret, String... scopes) {
        RegisteredClient.Builder builder = RegisteredClient.withId(id)
                .clientId(id)
                .clientSecret(encodedSecret)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .tokenSettings(TokenSettings.builder().accessTokenTimeToLive(Duration.ofMinutes(5)).build());
        for (String scope : scopes) {
            builder.scope(scope);
        }
        return builder.build();
    }

    /**
     * Agrega "email" y "roles" a los access tokens de USUARIOS (no a los de servicio).
     * El "sub" ya es el UUID del usuario (ver AppUserDetailsService).
     * Se relee la base en cada emisión/refresh, así los cambios de rol se reflejan.
     */
    @Bean
    OAuth2TokenCustomizer<JwtEncodingContext> tokenCustomizer(UserAccountRepository users) {
        return context -> {
            if (!OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                return;
            }
            if (AuthorizationGrantType.CLIENT_CREDENTIALS.equals(context.getAuthorizationGrantType())) {
                return;
            }
            UUID userId;
            try {
                userId = UUID.fromString(context.getPrincipal().getName());
            } catch (IllegalArgumentException e) {
                return;
            }
            users.findById(userId).ifPresent(user -> context.getClaims()
                    .claim("email", user.getEmail())
                    .claim("roles", user.getRoles().stream().map(Role::name).sorted().toList()));
        };
    }
}
