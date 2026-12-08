package fr.exemple.bibliotheque.avant;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record EmpruntAnemique(Long id, String isbn, long membre, LocalDate debut,
                              LocalDate finPrevue, LocalDate retour) {

    public boolean enCours() {
        return retour == null;
    }

    public long retard(LocalDate reference) {
        LocalDate fin = retour == null ? reference : retour;
        return Math.max(0, ChronoUnit.DAYS.between(finPrevue, fin));
    }
}
