package fr.exemple.bibliotheque.patterns.domaine;

/** Les catégories qui portent les règles de prêt. */
public enum CategorieAdherent {
    ADULTE("adulte"),
    ETUDIANT("étudiant"),
    SENIOR("senior");

    private final String libelle;

    CategorieAdherent(String libelle) {
        this.libelle = libelle;
    }

    public String libelle() {
        return libelle;
    }
}
