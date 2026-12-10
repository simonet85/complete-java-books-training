package fr.exemple.bibliotheque.patterns.validation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import fr.exemple.bibliotheque.patterns.pret.ReglesPret;
import java.util.List;

public final class ValidateurLimite extends Validateur {

    @Override
    protected void verifier(DemandeEmprunt demande, List<Emprunt> emprunts) {
        long actifs = emprunts.stream()
                .filter(e -> !e.estRendu())
                .filter(e -> e.membre().id().equals(demande.membre().id()))
                .count();
        int maximum = ReglesPret.pour(demande.membre()).maximumEmprunts(demande.membre());
        if (actifs >= maximum) {
            throw new IllegalStateException("limite de " + maximum
                    + " emprunts atteinte pour " + demande.membre().nom());
        }
    }
}
