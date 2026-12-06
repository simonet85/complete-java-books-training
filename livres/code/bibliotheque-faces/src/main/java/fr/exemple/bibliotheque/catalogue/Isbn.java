package fr.exemple.bibliotheque.catalogue;

/** Un ISBN à 13 chiffres : un objet valeur, toujours valide. */
public record Isbn(String valeur) {

    public Isbn {
        if (valeur == null || !valeur.matches("\\d{13}")) {
            throw new IllegalArgumentException("ISBN invalide : " + valeur);
        }
    }

    @Override
    public String toString() {
        return valeur;
    }
}
