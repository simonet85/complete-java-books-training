package fr.exemple.bibliotheque.cloud;

import java.util.ArrayList;
import java.util.List;

/** Catalogue deterministe : memes ISBN, memes titres a chaque campagne. */
public final class Generateur {

    private static final String[] GENRES = {
            "Roman", "Essai", "Poesie", "Fantasy", "Science-fiction", "Histoire"
    };
    private static final String[] AUTEURS = {
            "Adrien Malet", "Awa Koffi", "Camille Roy", "Diane Sato",
            "Elie Ndiaye", "Fatou Diallo", "Gilles Perrin", "Hana Mori"
    };
    private static final String[] TITRES = {
            "La mer au bout de la nuit", "Le silence des quais", "Cartographie du vent",
            "Les heures claires", "Un hiver a Lisbonne", "Le jardin des nombres",
            "Rue des bibliotheques", "La patience des cartes", "L'ombre du compas",
            "Le dernier lecteur"
    };

    public static List<Livre> livres(int nombre) {
        List<Livre> livres = new ArrayList<>(nombre);
        for (int i = 1; i <= nombre; i++) {
            String isbn = String.format("978%010d", i);
            String titre = i == 42 ? TITRES[0] : TITRES[(i - 1) % TITRES.length] + " (" + i + ")";
            String auteur = i == 42 ? "Adrien Malet" : AUTEURS[(i - 1) % AUTEURS.length];
            String genre = i == 42 ? "Fantasy" : GENRES[(i - 1) % GENRES.length];
            int annee = i == 42 ? 2018 : 1950 + (i * 7) % 75;
            livres.add(new Livre(isbn, titre, auteur, genre, annee));
        }
        return livres;
    }

    public static Emprunt emprunt(String empruntId, String isbn, String adherent) {
        return new Emprunt(empruntId, isbn, adherent, "2026-12-09T10:00:00Z");
    }

    private Generateur() {
    }
}
