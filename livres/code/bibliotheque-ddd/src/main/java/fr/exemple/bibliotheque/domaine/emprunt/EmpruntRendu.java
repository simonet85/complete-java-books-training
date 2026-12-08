package fr.exemple.bibliotheque.domaine.emprunt;

import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.livre.Isbn;

import java.time.LocalDate;

public record EmpruntRendu(EmpruntId emprunt, Isbn isbn, AdherentId adherent,
                           LocalDate date, long joursRetard) implements EvenementEmprunt {

    @Override
    public String type() {
        return "EmpruntRendu";
    }

    @Override
    public String resume() {
        String retard = joursRetard == 0 ? "à temps" : joursRetard + " jour(s) de retard";
        return "emprunt " + emprunt + " rendu (" + retard + ") par " + adherent;
    }
}
