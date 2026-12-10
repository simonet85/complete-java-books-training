package fr.exemple.bibliotheque.qualite.propre;

import java.util.Objects;

/** ISBN a treize chiffres, prefixe 97, normalise a la construction. */
public record Isbn(String valeur) {

    public static final int LONGUEUR = 13;
    public static final String PREFIXE = "97";

    public Isbn {
        Objects.requireNonNull(valeur, "valeur");
        if (valeur.length() != LONGUEUR || !valeur.startsWith(PREFIXE) || !numerique(valeur)) {
            throw new IllegalArgumentException("ISBN invalide : " + valeur);
        }
    }

    private static boolean numerique(String texte) {
        for (int i = 0; i < texte.length(); i++) {
            if (!Character.isDigit(texte.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** Accepte les tirets et espaces de saisie, refuse le reste. */
    public static Isbn depuis(String texte) {
        if (texte == null) {
            throw new IllegalArgumentException("ISBN absent");
        }
        return new Isbn(texte.replace("-", "").replace(" ", ""));
    }

    @Override
    public String toString() {
        return valeur;
    }
}
