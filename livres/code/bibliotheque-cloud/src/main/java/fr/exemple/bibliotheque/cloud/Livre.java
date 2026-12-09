package fr.exemple.bibliotheque.cloud;

/** Un livre du catalogue, tel qu'il est stocke puis indexe. */
public record Livre(String isbn, String titre, String auteur, String genre, int annee) {

    public Livre {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("isbn obligatoire");
        }
        if (!isbn.matches("\\d{13}")) {
            throw new IllegalArgumentException("isbn a 13 chiffres attendu : " + isbn);
        }
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("titre obligatoire");
        }
        if (annee < 1900 || annee > 2030) {
            throw new IllegalArgumentException("annee hors bornes : " + annee);
        }
    }

    public String cleObjet() {
        return CleObjet.livre(isbn);
    }
}
