package fr.exemple.bibliotheque.livre;

/** Ce que l'API renvoie pour un livre : ses champs et sa disponibilité calculée. */
public record LivreReponse(
        String isbn,
        String titre,
        String auteur,
        String genre,
        int annee,
        boolean disponible) {

    public static LivreReponse depuis(Livre livre, boolean disponible) {
        return new LivreReponse(
                livre.getIsbn(),
                livre.getTitre(),
                livre.getAuteur(),
                livre.getGenre(),
                livre.getAnnee(),
                disponible);
    }
}
