package fr.exemple.bibliotheque.patterns.domaine;

import java.math.BigDecimal;
import java.time.LocalDate;

/** La date prévue est dépassée ; le retour calcule la pénalité. */
public final class EtatEnRetard implements EtatEmprunt {

    @Override
    public String nom() {
        return "EN_RETARD";
    }

    @Override
    public boolean estRendu() {
        return false;
    }

    @Override
    public boolean estEnRetard(Emprunt emprunt, LocalDate date) {
        return true;
    }

    @Override
    public EtatEmprunt constater(Emprunt emprunt, LocalDate date) {
        return this;
    }

    @Override
    public EtatEmprunt rendre(Emprunt emprunt, LocalDate date) {
        emprunt.enregistrerRetour(date);
        long jours = emprunt.joursRetard(date);
        BigDecimal penalite = emprunt.regle().penaliteParJour(emprunt.membre())
                .multiply(BigDecimal.valueOf(jours));
        emprunt.enregistrerPenalite(penalite);
        return new EtatRendu();
    }
}
