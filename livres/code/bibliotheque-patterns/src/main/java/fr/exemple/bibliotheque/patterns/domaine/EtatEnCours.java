package fr.exemple.bibliotheque.patterns.domaine;

import java.time.LocalDate;

/** L'emprunt est ouvert et la date de retour prévue n'est pas dépassée. */
public final class EtatEnCours implements EtatEmprunt {

    @Override
    public String nom() {
        return "EN_COURS";
    }

    @Override
    public boolean estRendu() {
        return false;
    }

    @Override
    public boolean estEnRetard(Emprunt emprunt, LocalDate date) {
        return date.isAfter(emprunt.dateRetourPrevue());
    }

    @Override
    public EtatEmprunt constater(Emprunt emprunt, LocalDate date) {
        return estEnRetard(emprunt, date) ? new EtatEnRetard() : this;
    }

    @Override
    public EtatEmprunt rendre(Emprunt emprunt, LocalDate date) {
        if (estEnRetard(emprunt, date)) {
            return new EtatEnRetard().rendre(emprunt, date);
        }
        emprunt.enregistrerRetour(date);
        return new EtatRendu();
    }
}
