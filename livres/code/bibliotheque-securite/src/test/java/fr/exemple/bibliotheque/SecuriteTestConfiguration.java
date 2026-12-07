package fr.exemple.bibliotheque;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

/**
 * Pour les tests sans Keycloak : les jetons sont simulés par le post-processeur jwt().
 * Ce décodeur ne sert jamais ; il évite que Spring Boot interroge le vrai fournisseur.
 */
@TestConfiguration(proxyBeanMethods = false)
public class SecuriteTestConfiguration {

    @Bean
    JwtDecoder jwtDecoder() {
        return jeton -> {
            throw new JwtException("les tests simulent le jeton avec jwt()");
        };
    }
}
