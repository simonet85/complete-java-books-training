package bibliotheque.domaine;

import bibliotheque.outils.Calendrier;
import java.time.LocalDate;
import java.util.Objects;

/** Un emprunt ; retour vaut null tant que le livre n'est pas rendu. */
public record Emprunt(Long id, String isbn, long idMembre,
                      LocalDate debut, LocalDate finPrevue, LocalDate retour)
        implements Identifiable<Long> {

    public Emprunt {
        Objects.requireNonNull(isbn, "isbn obligatoire");
        Objects.requireNonNull(debut, "date de début obligatoire");
        if (finPrevue.isBefore(debut)) {
            throw new IllegalArgumentException("fin prévue avant le début");
        }
    }

    @Override
    public Long getId() {
        return id;
    }

    public boolean enCours() {
        return retour == null;
    }

    /** Retard à la date du retour, ou à « aujourdhui » si le livre n'est pas encore rendu. */
    public long joursDeRetard(LocalDate aujourdhui) {
        return Calendrier.joursDeRetard(finPrevue, enCours() ? aujourdhui : retour);
    }

    /** Un record ne change pas : on renvoie une copie marquée comme rendue. */
    public Emprunt rendu(LocalDate date) {
        return new Emprunt(id, isbn, idMembre, debut, finPrevue, date);
    }
}
