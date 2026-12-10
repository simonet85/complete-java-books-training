package fr.exemple.bibliotheque.patterns.validation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.util.List;

public final class ValidateurLivreDisponible extends Validateur {

    @Override
    protected void verifier(DemandeEmprunt demande, List<Emprunt> emprunts) {
        boolean dejaEmprunte = emprunts.stream()
                .anyMatch(e -> !e.estRendu()
                        && e.livre().isbn().equals(demande.livre().isbn()));
        if (dejaEmprunte) {
            throw new IllegalStateException("livre déjà emprunté : " + demande.livre().titre());
        }
    }
}
