package fr.exemple.bibliotheque.patterns.validation;

import fr.exemple.bibliotheque.patterns.domaine.Emprunt;
import java.util.List;

/** Un maillon de la chaîne : il vérifie sa règle, puis passe la main. */
public abstract class Validateur {

    private Validateur suivant;

    public Validateur puis(Validateur prochain) {
        this.suivant = prochain;
        return prochain;
    }

    public final void valider(DemandeEmprunt demande, List<Emprunt> emprunts) {
        verifier(demande, emprunts);
        if (suivant != null) {
            suivant.valider(demande, emprunts);
        }
    }

    protected abstract void verifier(DemandeEmprunt demande, List<Emprunt> emprunts);
}
