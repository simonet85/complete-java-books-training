package fr.exemple.bibliotheque.patterns.validation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.util.List;

public final class ValidateurMembreActif extends Validateur {

    @Override
    protected void verifier(DemandeEmprunt demande, List<Emprunt> emprunts) {
        if (!demande.membre().actif()) {
            throw new IllegalStateException("membre inactif : " + demande.membre().nom());
        }
    }
}
