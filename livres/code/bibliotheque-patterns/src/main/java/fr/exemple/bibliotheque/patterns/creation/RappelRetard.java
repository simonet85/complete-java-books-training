package fr.exemple.bibliotheque.patterns.creation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.time.LocalDate;

public final class RappelRetard implements Notification {

    private final Emprunt emprunt;
    private final LocalDate date;

    public RappelRetard(Emprunt emprunt, LocalDate date) {
        this.emprunt = emprunt;
        this.date = date;
    }

    @Override
    public String sujet() {
        return "Retour en retard";
    }

    @Override
    public String message() {
        return "L'emprunt " + emprunt.id() + " (" + emprunt.livre().titre()
                + ") est en retard de " + emprunt.joursRetard(date) + " jour(s).";
    }
}
