package fr.exemple.bibliotheque;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Un exemplaire d'un livre, prêté à un adhérent. */
public class Emprunt {

    private final Livre livre;
    private final Adherent adherent;
    private final LocalDate debut;
    private final LocalDate retourPrevu;
    private LocalDate rendu;

    public Emprunt(Livre livre, Adherent adherent, LocalDate debut, LocalDate retourPrevu) {
        this.livre = livre;
        this.adherent = adherent;
        this.debut = debut;
        this.retourPrevu = retourPrevu;
    }

    public Livre livre() { return livre; }
    public Adherent adherent() { return adherent; }
    public LocalDate debut() { return debut; }
    public LocalDate retourPrevu() { return retourPrevu; }
    public LocalDate rendu() { return rendu; }

    public boolean estRendu() {
        return rendu != null;
    }

    void rendre(LocalDate date) {
        if (estRendu()) {
            throw new EmpruntImpossibleException("déjà rendu le " + rendu);
        }
        this.rendu = date;
    }

    /** En retard : rendu après la date prévue, ou pas encore rendu alors que la date est passée. */
    public boolean estEnRetard(LocalDate aujourdhui) {
        LocalDate fin = estRendu() ? rendu : aujourdhui;
        return fin.isAfter(retourPrevu);
    }

    /** Le nombre de jours de retard (0 si l'emprunt n'est pas en retard). */
    public long joursDeRetard(LocalDate aujourdhui) {
        if (!estEnRetard(aujourdhui)) {
            return 0;
        }
        LocalDate fin = estRendu() ? rendu : aujourdhui;
        return ChronoUnit.DAYS.between(retourPrevu, fin);
    }
}
