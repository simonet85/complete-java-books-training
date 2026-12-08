package fr.exemple.bibliotheque.domaine.livre;

import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;

import java.util.Locale;

/** Numéro international normalisé du livre, sans espaces ni tirets. */
public record Isbn(String valeur) {

    public Isbn {
        String normalise = valeur == null ? "" : valeur.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        if (!normalise.matches("\\d{9}[\\dX]|\\d{13}")) {
            throw new RegleMetierException("ISBN_INVALIDE",
                    "ISBN invalide (10 ou 13 chiffres attendus) : " + valeur);
        }
        valeur = normalise;
    }

    public static Isbn de(String valeur) {
        return new Isbn(valeur);
    }

    @Override
    public String toString() {
        return valeur;
    }
}
