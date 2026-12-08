package fr.exemple.bibliotheque.domaine.service;

import fr.exemple.bibliotheque.domaine.adherent.Formule;
import fr.exemple.bibliotheque.domaine.emprunt.Periode;

import java.time.LocalDate;

/** Règles de prêt communes à toutes les bibliothèques de la série. */
public final class PolitiquePret {

    public static final int DUREE_JOURS = 21;
    public static final double PENALITE_STANDARD = 0.50;
    public static final double PENALITE_ETUDIANT = 0.20;
    public static final double PLAFOND_ETUDIANT = 5.00;

    public Periode periodeDe(LocalDate debut) {
        return Periode.de(debut, DUREE_JOURS);
    }

    public int quota(Formule formule) {
        return formule.quota();
    }

    public double penalite(Formule formule, long joursRetard) {
        if (joursRetard <= 0) {
            return 0.0;
        }
        if (formule == Formule.ETUDIANT) {
            return Math.min(joursRetard * PENALITE_ETUDIANT, PLAFOND_ETUDIANT);
        }
        return joursRetard * PENALITE_STANDARD;
    }
}
