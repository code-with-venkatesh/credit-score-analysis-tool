package com.nordhamn.user;

import java.util.Map;
import java.util.UUID;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The private key signs the token and never leaves this service.
 * The other services read only the public key from /oauth2/jwks.
 *
 * For learning, a new key is made at every start, so old tokens stop working after a restart.
 * In a real company the key comes from a vault and all instances use the same one.
 */
@Configuration
public class KeyConfig {

    @Bean
    RSAKey rsaKey() throws JOSEException {
        return new RSAKeyGenerator(2048).keyID(UUID.randomUUID().toString()).generate();
    }

    @Bean
    JwtEncoder jwtEncoder(RSAKey rsaKey) {
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaKey)));
    }

    @RestController
    static class JwksController {

        private final Map<String, Object> publicKeys;

        JwksController(RSAKey rsaKey) {
            this.publicKeys = new JWKSet(rsaKey.toPublicJWK()).toJSONObject();
        }

        @GetMapping("/oauth2/jwks")
        Map<String, Object> publicKeys() {
            return publicKeys;
        }
    }
}
