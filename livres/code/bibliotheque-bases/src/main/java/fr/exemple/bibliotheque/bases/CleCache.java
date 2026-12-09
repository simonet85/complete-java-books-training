package fr.exemple.bibliotheque.bases;

/** Les cles Redis, au meme endroit que la regle de nommage. */
public final class CleCache {

    public static final String NOUVEAUTES = "nouveautes";
    public static final String GENRES = "genres";

    private CleCache() {
    }

    public static String cle(String isbn) {
        String propre = isbn == null ? "" : isbn.trim();
        if (!propre.matches("\\d{13}")) {
            throw new IllegalArgumentException("ISBN invalide : " + isbn);
        }
        return "livre:json:" + propre;
    }
}
