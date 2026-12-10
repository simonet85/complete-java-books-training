package fr.exemple.bibliotheque.patterns.domaine;

import java.time.LocalDate;

/** L'emprunt est clos : aucune transition de retour n'est plus possible. */
public final class EtatRendu implements EtatEmprunt {

    @Override
    public String nom() {
        return "RENDU";
    }

    @Override
    public boolean estRendu() {
        return true;
    }

    @Override
    public boolean estEnRetard(Emprunt emprunt, LocalDate date) {
        return false;
    }

    @Override
    public EtatEmprunt constater(Emprunt emprunt, LocalDate date) {
        return this;
    }

    @Override
    public EtatEmprunt rendre(Emprunt emprunt, LocalDate date) {
        throw new IllegalStateException("l'emprunt " + emprunt.id() + " est déjà rendu");
    }
}
