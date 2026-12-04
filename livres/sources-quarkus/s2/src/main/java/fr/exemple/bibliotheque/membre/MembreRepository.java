package fr.exemple.bibliotheque.membre;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

/** Toutes les méthodes classiques (persist, findById, listAll, count...) viennent de PanacheRepository. */
@ApplicationScoped
public class MembreRepository implements PanacheRepository<Membre> {

    public java.util.List<Membre> rechercher(String debut) {
        return list("lower(nom) like ?1", debut.toLowerCase() + "%");
    }

    public Optional<Membre> parEmail(String email) {
        return find("email", email).firstResultOptional();
    }
}
