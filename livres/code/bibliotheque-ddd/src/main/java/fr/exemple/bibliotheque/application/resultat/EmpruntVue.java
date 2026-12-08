package fr.exemple.bibliotheque.application.resultat;

import fr.exemple.bibliotheque.domaine.emprunt.Emprunt;
import fr.exemple.bibliotheque.domaine.emprunt.EmpruntId;

import java.time.LocalDate;

public record EmpruntVue(EmpruntId id, String isbn, String adherent, int numeroExemplaire,
                         LocalDate debut, LocalDate finPrevue, LocalDate retour) {

    public static EmpruntVue de(Emprunt emprunt) {
        return new EmpruntVue(emprunt.id(), emprunt.isbn().valeur(), emprunt.adherent().valeur(),
                emprunt.numeroExemplaire(), emprunt.periode().debut(),
                emprunt.periode().finPrevue(), emprunt.retour());
    }

    public boolean enCours() {
        return retour == null;
    }
}
