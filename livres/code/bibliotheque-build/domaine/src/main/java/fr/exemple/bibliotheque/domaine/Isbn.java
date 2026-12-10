package fr.exemple.bibliotheque.domaine;

import java.util.Objects;

/** Un ISBN-13 valide ; la forme est vérifiée à la construction. */
public final class Isbn {

    private static final int LONGUEUR = 13;

    private final String valeur;

    private Isbn(String valeur) {
        this.valeur = valeur;
    }

    public static Isbn depuis(String texte) {
        Objects.requireNonNull(texte, "isbn");
        String propre = texte.replace("-", "").replace(" ", "");
        if (propre.length() != LONGUEUR) {
            throw new IllegalArgumentException("ISBN attendu sur 13 chiffres : " + texte);
        }
        for (int i = 0; i < propre.length(); i++) {
            if (!Character.isDigit(propre.charAt(i))) {
                throw new IllegalArgumentException("ISBN non numerique : " + texte);
            }
        }
        if (!propre.startsWith("978") && !propre.startsWith("979")) {
            throw new IllegalArgumentException("ISBN doit commencer par 978 ou 979 : " + texte);
        }
        return new Isbn(propre);
    }

    public String valeur() {
        return valeur;
    }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof Isbn isbn && valeur.equals(isbn.valeur);
    }

    @Override
    public int hashCode() {
        return valeur.hashCode();
    }

    @Override
    public String toString() {
        return valeur;
    }
}
