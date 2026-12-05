package fr.exemple.bibliotheque;

/** Un livre du catalogue. */
public record Livre(String isbn, String titre, String auteur) {

    /** Le titre et l'auteur, pour l'affichage. */
    public String fiche() {
        return titre.toUpperCase() + " (" + auteur + ")";
    }
}
