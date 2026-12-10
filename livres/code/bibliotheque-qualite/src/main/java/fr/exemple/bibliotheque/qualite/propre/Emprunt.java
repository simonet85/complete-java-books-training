package fr.exemple.bibliotheque.qualite.propre;

import java.time.LocalDate;
import java.util.Objects;

/** Un pret calcule par les regles de la bibliotheque. */
public record Emprunt(Isbn isbn, String membre, LocalDate debut, LocalDate echeance,
        Categorie categorie) {

    public Emprunt {
        Objects.requireNonNull(isbn, "isbn");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(echeance, "echeance");
        Objects.requireNonNull(categorie, "categorie");
        if (membre == null || membre.isBlank()) {
            throw new IllegalArgumentException("membre absent");
        }
    }

    public boolean enRetard(LocalDate jour) {
        return jour.isAfter(echeance);
    }
}
