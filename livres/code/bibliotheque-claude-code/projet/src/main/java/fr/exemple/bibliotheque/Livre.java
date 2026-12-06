package fr.exemple.bibliotheque;

/** Un titre du catalogue. exemplaires : le nombre d'exemplaires que possède la bibliothèque. */
public record Livre(String isbn, String titre, String auteur, int exemplaires) {

    public Livre {
        if (isbn == null || !isbn.matches("\\d{13}")) {
            throw new IllegalArgumentException("ISBN invalide : " + isbn);
        }
        if (exemplaires < 1) {
            throw new IllegalArgumentException("il faut au moins un exemplaire : " + titre);
        }
    }
}
