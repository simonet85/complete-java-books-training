package fr.exemple.bibliotheque.securite;

import fr.exemple.bibliotheque.membre.Membre;
import fr.exemple.bibliotheque.membre.MembreRepository;
import java.util.Optional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Le pont entre le jeton et nos données : le claim « preferred_username » du JWT
 * est l'identifiant du membre. Les règles SpEL et le service s'appuient sur cette classe.
 */
@Component
public class UtilisateurCourant {

    private final MembreRepository membres;

    UtilisateurCourant(MembreRepository membres) {
        this.membres = membres;
    }

    public boolean estBibliothecaire() {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        return authentification != null && authentification.getAuthorities().stream()
                .anyMatch(a -> "ROLE_BIBLIOTHECAIRE".equals(a.getAuthority()));
    }

    public Optional<Membre> membre() {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        if (authentification instanceof JwtAuthenticationToken jeton) {
            String identifiant = jeton.getToken().getClaimAsString("preferred_username");
            if (identifiant != null) {
                return membres.findByIdentifiant(identifiant);
            }
        }
        return Optional.empty();
    }

    public Long idMembre() {
        return membre().map(Membre::getId)
                .orElseThrow(() -> new AccessDeniedException("aucun membre associé à ce compte"));
    }
}
