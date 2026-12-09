package fr.exemple.bibliotheque.bases;

import java.time.LocalDateTime;

/** Le curseur de pagination : la date et l'ISBN de la derniere ligne lue. */
public record Curseur(LocalDateTime creeLe, String isbn) {

    public static Curseur decoder(String texte) {
        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException("curseur vide");
        }
        int barre = texte.indexOf('|');
        if (barre < 0) {
            throw new IllegalArgumentException("curseur attendu date|isbn : " + texte);
        }
        LocalDateTime date = LocalDateTime.parse(texte.substring(0, barre), Livre.FORMAT);
        String isbn = texte.substring(barre + 1);
        if (!isbn.matches("\\d{13}")) {
            throw new IllegalArgumentException("ISBN invalide dans le curseur : " + isbn);
        }
        return new Curseur(date, isbn);
    }

    public String encoder() {
        return Livre.FORMAT.format(creeLe) + "|" + isbn;
    }
}
