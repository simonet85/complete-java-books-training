package fr.exemple.bibliotheque.securite;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * La chaîne de filtres de l'API :
 *  - chaque requête doit porter un jeton JWT valide, sauf la sonde de santé ;
 *  - les rôles Keycloak deviennent des autorités Spring (ROLE_BIBLIOTHECAIRE...) ;
 *  - les écritures du catalogue et les membres sont réservés aux bibliothécaires ;
 *  - @EnableMethodSecurity active @PreAuthorize pour les règles plus fines (appartenance).
 */
@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
public class SecuriteConfiguration {

    @Bean
    SecurityFilterChain chaine(HttpSecurity http, RefusSecurite refus) throws Exception {
        http
            // API sans navigateur ni session : un jeton par requête, pas de cookie
            .csrf(csrf -> csrf.disable())
            // en développement, Angular tourne sur http://localhost:4200 : autre origine
            .cors(withDefaults())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(requetes -> requetes
                // l'application Angular (fichiers statiques) est publique ; l'API ne l'est pas
                .requestMatchers("/", "/index.html", "/*.js", "/*.css", "/*.ico", "/*.svg", "/*.png")
                .permitAll()
                // la sonde de sante reste ouverte (Docker, orchestrateurs)
                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                // les autres points Actuator demandent le role bibliothecaire (dont l'arret)
                .requestMatchers("/actuator/**").hasRole("BIBLIOTHECAIRE")
                // la gestion du catalogue et des membres est un geste de bibliothecaire
                .requestMatchers(HttpMethod.POST, "/livres").hasRole("BIBLIOTHECAIRE")
                .requestMatchers(HttpMethod.PUT, "/livres/*").hasRole("BIBLIOTHECAIRE")
                .requestMatchers(HttpMethod.DELETE, "/livres/*").hasRole("BIBLIOTHECAIRE")
                .requestMatchers("/membres", "/membres/**").hasRole("BIBLIOTHECAIRE")
                // tout le reste (consultation, emprunts) demande au moins un jeton valide
                .anyRequest().authenticated())
            // l'API est un resource server : elle valide les JWT emis par Keycloak
            .oauth2ResourceServer(oauth -> oauth
                .jwt(jwt -> jwt.jwtAuthenticationConverter(convertisseur()))
                .authenticationEntryPoint(refus)
                .accessDeniedHandler(refus));
        return http.build();
    }

    /**
     * Les origines autorisées à appeler l'API depuis un navigateur.
     * En production, l'application est servie par la même origine : cette liste ne sert
     * qu'au serveur de développement Angular (port 4200).
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:4200"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    private JwtAuthenticationConverter convertisseur() {
        JwtAuthenticationConverter convertisseur = new JwtAuthenticationConverter();
        convertisseur.setJwtGrantedAuthoritiesConverter(new ConvertisseurAutorites());
        return convertisseur;
    }
}
