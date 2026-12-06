package bibliotheque.outils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Petits calculs de dates de la bibliothèque (chapitre 0). */
public final class Calendrier {

    private Calendrier() { }

    /** Date de retour : début + durée ; si elle tombe un dimanche (fermé), on passe au lundi. */
    public static LocalDate dateRetour(LocalDate debut, int jours) {
        LocalDate retour = debut.plusDays(jours);
        return retour.getDayOfWeek() == DayOfWeek.SUNDAY ? retour.plusDays(1) : retour;
    }

    /** Nombre de jours de retard (0 si rendu à temps). */
    public static long joursDeRetard(LocalDate finPrevue, LocalDate retourEffectif) {
        return Math.max(0, ChronoUnit.DAYS.between(finPrevue, retourEffectif));
    }

    /** Horaires d'ouverture selon le jour (switch-expression, Java 14). */
    public static String horaires(DayOfWeek jour) {
        return switch (jour) {
            case SUNDAY -> "fermé";
            case SATURDAY -> "9h-13h";
            default -> "9h-18h";
        };
    }
}
