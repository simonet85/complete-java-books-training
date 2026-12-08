package fr.exemple.bibliotheque.domaine.emprunt;

import fr.exemple.bibliotheque.domaine.adherent.AdherentId;
import fr.exemple.bibliotheque.domaine.livre.Isbn;

import java.time.LocalDate;

public record EmpruntOuvert(EmpruntId emprunt, Isbn isbn, AdherentId adherent,
                            int numeroExemplaire, LocalDate date) implements EvenementEmprunt {

    @Override
    public String type() {
        return "EmpruntOuvert";
    }

    @Override
    public String resume() {
        return "emprunt " + emprunt + " ouvert : " + isbn + " exemplaire " + numeroExemplaire
                + " par " + adherent;
    }
}
