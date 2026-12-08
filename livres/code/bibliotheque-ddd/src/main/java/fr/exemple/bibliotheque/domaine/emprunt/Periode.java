package fr.exemple.bibliotheque.domaine.emprunt;

import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;

import java.time.DayOfWeek;
import java.time.LocalDate;

public record Periode(LocalDate debut, LocalDate finPrevue) {

    public Periode {
        if (debut == null || finPrevue == null) {
            throw new RegleMetierException("PERIODE_INVALIDE", "les deux dates sont obligatoires");
        }
        if (finPrevue.isBefore(debut)) {
            throw new RegleMetierException("PERIODE_INVALIDE",
                    "fin prévue avant le début : " + finPrevue);
        }
    }

    /** Date de retour : début + durée, décalée au lundi si elle tombe un dimanche. */
    public static Periode de(LocalDate debut, int jours) {
        if (jours <= 0) {
            throw new RegleMetierException("DUREE_INVALIDE", "durée strictement positive attendue");
        }
        LocalDate fin = debut.plusDays(jours);
        if (fin.getDayOfWeek() == DayOfWeek.SUNDAY) {
            fin = fin.plusDays(1);
        }
        return new Periode(debut, fin);
    }

    public boolean contient(LocalDate date) {
        return !date.isBefore(debut) && !date.isAfter(finPrevue);
    }
}
