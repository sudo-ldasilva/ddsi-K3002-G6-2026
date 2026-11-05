package com.ddsi.autenticacion.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Clave de firma de los JWT. En producción DEBE venir de configuración: si se generara en cada
 * arranque, un reinicio invalidaría todos los tokens emitidos.
 */
@Configuration
public class JwtKeyConfig {

    private static final Logger log = LoggerFactory.getLogger(JwtKeyConfig.class);

    @Bean
    KeyPair jwtSigningKeyPair(@Value("${app.jwt.private-key:}") String privatePem,
                              @Value("${app.jwt.public-key:}") String publicPem) throws Exception {
        if (privatePem.isBlank() || publicPem.isBlank()) {
            log.warn("JWT_PRIVATE_KEY/JWT_PUBLIC_KEY no definidas: se genera un par EFÍMERO. Solo para desarrollo.");
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        }
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PrivateKey priv = kf.generatePrivate(new PKCS8EncodedKeySpec(decodePem(privatePem)));
        PublicKey pub = kf.generatePublic(new X509EncodedKeySpec(decodePem(publicPem)));
        return new KeyPair(pub, priv);
    }

    /** Fuente de claves con la que el Authorization Server firma los tokens (y publica /oauth2/jwks). */
    @Bean
    JWKSource<SecurityContext> jwkSource(KeyPair jwtSigningKeyPair) throws Exception {
        RSAKey rsaKey = new RSAKey.Builder((RSAPublicKey) jwtSigningKeyPair.getPublic())
                .privateKey(jwtSigningKeyPair.getPrivate())
                .keyIDFromThumbprint() // kid estable: depende solo de la clave pública
                .build();
        return new ImmutableJWKSet<>(new JWKSet(rsaKey));
    }

    /**
     * Decodificador para los endpoints que aceptan access tokens propios (por ejemplo /userinfo).
     * Se arma con la clave pública, sin depender de clases que cambiaron de paquete en Security 7.
     */
    @Bean
    JwtDecoder jwtDecoder(KeyPair jwtSigningKeyPair) {
        return NimbusJwtDecoder.withPublicKey((RSAPublicKey) jwtSigningKeyPair.getPublic()).build();
    }

    private static byte[] decodePem(String pem) {
        String body = pem.replace("\\n", "\n")
                .replaceAll("-----BEGIN [A-Z ]+-----", "")
                .replaceAll("-----END [A-Z ]+-----", "")
                .replaceAll("\\s", "");
        return Base64.getDecoder().decode(body);
    }
}
