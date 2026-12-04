package fr.exemple.bibliotheque.livre;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.util.List;
import java.util.Optional;

/**
 * Un livre du catalogue, en style « Active Record » :
 * l'entité porte ses données ET sait se lire / s'enregistrer elle-même.
 */
@Entity
public class Livre extends PanacheEntity {      // fournit l'identifiant « id »

    @Column(unique = true, nullable = false)
    public String isbn;

    @Column(nullable = false)
    public String titre;

    @Column(nullable = false)
    public String auteur;

    public String genre;

    public int annee;

    public static Optional<Livre> parIsbn(String isbn) {
        return find("isbn", isbn).firstResultOptional();
    }

    public static List<Livre> parGenre(String genre) {
        return list("genre", io.quarkus.panache.common.Sort.by("annee"), genre);
    }

    public static List<Livre> parAuteur(String auteur) {
        return list("auteur", auteur);
    }
}
