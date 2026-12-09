package fr.exemple.bibliotheque.cloud;

import java.util.Locale;

/** Fabrique les cles S3 et normalise les identifiants. */
public final class CleObjet {

    public static String livre(String isbn) {
        return "livres/" + chiffres(isbn) + ".json";
    }

    public static String emprunt(String empruntId) {
        return "retours/" + empruntId + ".json";
    }

    public static String exportCatalogue() {
        return "exports/catalogue.csv";
    }

    public static String chiffres(String isbn) {
        if (isbn == null) {
            throw new IllegalArgumentException("isbn obligatoire");
        }
        String propre = isbn.replace("-", "").replace(" ", "").trim();
        if (!propre.matches("\\d{13}")) {
            throw new IllegalArgumentException("isbn a 13 chiffres attendu : " + isbn);
        }
        return propre;
    }

    public static String prefixeGenre(String genre) {
        if (genre == null || !genre.matches("[a-z-]{2,20}")) {
            throw new IllegalArgumentException("genre en minuscules attendu : " + genre);
        }
        return "genres/" + genre.toLowerCase(Locale.ROOT) + "/";
    }

    private CleObjet() {
    }
}
