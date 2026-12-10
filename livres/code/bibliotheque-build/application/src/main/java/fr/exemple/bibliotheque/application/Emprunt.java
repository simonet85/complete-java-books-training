package fr.exemple.bibliotheque.application;

import fr.exemple.bibliotheque.domaine.Livre;
import java.math.BigDecimal;

public record Emprunt(Livre livre, int joursConserves, int joursRetard, BigDecimal penalite) {

    public boolean enRetard() {
        return joursRetard > 0;
    }
}
