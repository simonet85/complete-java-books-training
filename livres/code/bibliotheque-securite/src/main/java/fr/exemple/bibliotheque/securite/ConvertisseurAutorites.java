package fr.exemple.bibliotheque.securite;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

/**
 * Keycloak range les rôles du realm dans le claim « realm_access.roles ».
 * Le convertisseur de Spring lit les portées (claim « scope ») ; on ajoute les rôles,
 * avec le préfixe ROLE_ qu'attend hasRole() : ADHERENT devient ROLE_ADHERENT.
 */
public class ConvertisseurAutorites implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final JwtGrantedAuthoritiesConverter portees = new JwtGrantedAuthoritiesConverter();

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Set<GrantedAuthority> autorites = new LinkedHashSet<>(portees.convert(jwt));
        if (jwt.getClaim("realm_access") instanceof Map<?, ?> realm
                && realm.get("roles") instanceof Collection<?> roles) {
            for (Object role : roles) {
                autorites.add(new SimpleGrantedAuthority("ROLE_" + role));
            }
        }
        return autorites;
    }
}
