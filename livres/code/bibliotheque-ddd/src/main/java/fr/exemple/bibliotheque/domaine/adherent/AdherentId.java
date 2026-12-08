package fr.exemple.bibliotheque.domaine.adherent;

import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;

import java.util.Locale;

/** Identifiant d'adhérent, par exemple A-001. */
public record AdherentId(String valeur) {

    public AdherentId {
        String normalise = valeur == null ? "" : valeur.strip().toUpperCase(Locale.ROOT);
        if (!normalise.matches("[A-Z]-\\d{3}")) {
            throw new RegleMetierException("ADHERENT_ID_INVALIDE",
                    "identifiant d'adhérent invalide (A-001 attendu) : " + valeur);
        }
        valeur = normalise;
    }

    public static AdherentId de(String valeur) {
        return new AdherentId(valeur);
    }

    @Override
    public String toString() {
        return valeur;
    }
}
