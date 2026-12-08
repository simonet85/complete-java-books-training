package fr.exemple.bibliotheque.domaine.adherent;

import fr.exemple.bibliotheque.domaine.commun.RegleMetierException;

import java.util.Locale;

public enum Formule {

    STANDARD(3, "standard"),
    ETUDIANT(5, "étudiant");

    private final int quota;
    private final String libelle;

    Formule(int quota, String libelle) {
        this.quota = quota;
        this.libelle = libelle;
    }

    public int quota() {
        return quota;
    }

    public String libelle() {
        return libelle;
    }

    public static Formule depuis(String texte) {
        if (texte != null) {
            String normalise = texte.strip().toUpperCase(Locale.ROOT);
            for (Formule formule : values()) {
                if (formule.name().equals(normalise)) {
                    return formule;
                }
            }
        }
        throw new RegleMetierException("FORMULE_INVALIDE",
                "formule inconnue (STANDARD ou ETUDIANT attendue) : " + texte);
    }
}
