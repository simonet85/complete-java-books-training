package fr.exemple.bibliotheque.domaine.emprunt;

import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;

public record EmpruntId(long valeur) implements Comparable<EmpruntId> {

    public EmpruntId {
        if (valeur <= 0) {
            throw new RegleMetierException("EMPRUNT_ID_INVALIDE",
                    "identifiant d'emprunt strictement positif attendu : " + valeur);
        }
    }

    public static EmpruntId de(long valeur) {
        return new EmpruntId(valeur);
    }

    @Override
    public int compareTo(EmpruntId autre) {
        return Long.compare(valeur, autre.valeur);
    }

    @Override
    public String toString() {
        return "E-" + valeur;
    }
}
