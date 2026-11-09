package com.ddsi.autenticacion.config;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

/**
 * Componentes del servidor de autorización: clientes registrados, claves de firma y emisor.
 */
@Configuration
public class ServidorAutorizacionConfig {

    public static final String SCOPE_SERVICIOS = "servicios";

    @Bean
    public RegisteredClientRepository registeredClientRepository(PropiedadesAutorizacion props) {
        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        PropiedadesAutorizacion.ClienteWeb web = props.clientes().frontend();
        PropiedadesAutorizacion.ClienteServicio servicio = props.clientes().servicios();

        RegisteredClient frontend = RegisteredClient.withId(web.id())
                .clientId(web.id())
                .clientSecret(encoder.encode(requerido(web.secreto(), "FRONTEND_CLIENT_SECRET")))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri(web.redirectUri())
                .postLogoutRedirectUri(web.postLogoutRedirectUri())
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                .scope(OidcScopes.EMAIL)
                .clientSettings(ClientSettings.builder()
                        .requireAuthorizationConsent(false) // cliente propio: no se pide consentimiento
                        .requireProofKey(true)              // PKCE
                        .build())
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(props.tokens().accessToken())
                        .refreshTokenTimeToLive(props.tokens().refreshToken())
                        .reuseRefreshTokens(false)
                        .build())
                .build();

        RegisteredClient servicios = RegisteredClient.withId(servicio.id())
                .clientId(servicio.id())
                .clientSecret(encoder.encode(requerido(servicio.secreto(), "SERVICIOS_CLIENT_SECRET")))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .scope(SCOPE_SERVICIOS)
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(props.tokens().accessToken())
                        .build())
                .build();

        return new InMemoryRegisteredClientRepository(frontend, servicios);
    }

    /**
     * Clave RSA para firmar los JWT. Se genera al iniciar: al reiniciar el servicio los tokens
     * previos dejan de ser válidos y el frontend vuelve a pedir login (SSO silencioso si sigue
     * la sesión de Keycloak).
     */
    @Bean
    public JWKSource<SecurityContext> jwkSource() {
        KeyPair par = generarParRsa();
        RSAKey rsaKey = new RSAKey.Builder((RSAPublicKey) par.getPublic())
                .privateKey((RSAPrivateKey) par.getPrivate())
                .keyID(UUID.randomUUID().toString())
                .build();
        return new ImmutableJWKSet<>(new JWKSet(rsaKey));
    }

    /** Valida los tokens propios (endpoint userinfo y API /api/**). */
    @Bean
    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource, PropiedadesAutorizacion props) {
        DefaultJWTProcessor<SecurityContext> procesador = new DefaultJWTProcessor<>();
        procesador.setJWSKeySelector(new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, jwkSource));
        procesador.setJWSTypeVerifier((tipo, contexto) -> { });      // acepta "JWT" y "at+jwt"
        procesador.setJWTClaimsSetVerifier((claims, contexto) -> { }); // los claims los valida Spring
        NimbusJwtDecoder decoder = new NimbusJwtDecoder(procesador);
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(),
                new JwtIssuerValidator(props.issuer())));
        return decoder;
    }

    @Bean
    public AuthorizationServerSettings authorizationServerSettings(PropiedadesAutorizacion props) {
        return AuthorizationServerSettings.builder()
                .issuer(props.issuer())
                .build();
    }

    private static KeyPair generarParRsa() {
        try {
            KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
            generador.initialize(2048);
            return generador.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String requerido(String valor, String variable) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta configurar la variable de entorno " + variable);
        }
        return valor;
    }
}
