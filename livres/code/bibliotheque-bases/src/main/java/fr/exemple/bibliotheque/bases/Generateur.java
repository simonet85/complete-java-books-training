package fr.exemple.bibliotheque.bases;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Fabrique un catalogue reproductible : meme graine, memes livres, memes ISBN.
 * Les volumes sont assez gros pour que les plans d'execution soient interessants.
 */
public final class Generateur {

    public static final String[] GENRES = {
            "Roman", "Policier", "Science-fiction", "Fantasy",
            "Histoire", "Essai", "Poesie", "Jeunesse"
    };

    private static final String[] NOMS_FEMININS = {
            "mer", "nuit", "neige", "riviere", "montagne", "ville",
            "foret", "lumiere", "ombre", "reverie", "aube", "frontiere"
    };

    private static final String[] NOMS_MASCULINS = {
            "voyage", "jardin", "port", "feu", "horizon", "temps",
            "chemin", "livre", "orage", "cri", "songe"
    };

    private static final String[] AUTEURS = {
            "Camille Verdier", "Louis Marceau", "Amina Belkacem", "Victor Lassay",
            "Nora Fontaine", "Emile Ravel", "Sarah Delorme", "Hugo Bresson",
            "Leila Mansour", "Antoine Serre", "Maud Keravel", "Paul Estienne",
            "Ines Vasseur", "Marc Aurel", "Clara Nollet", "Yanis Ferrand",
            "Juliette Ambre", "Romain Vignal", "Ariane Coste", "Bastien Roche",
            "Salome Rieux", "Theo Lambert", "Lucie Vernon", "Adrien Malet",
            "Fatou Ndiaye", "Gaspard Lior", "Elise Charron", "Mathis Aubry",
            "Jeanne Soler", "Ivan Petrov", "Maya Lindqvist", "Sami Haddad",
            "Oceane Briand", "Felix Arnaud", "Rosa Mendes", "Noe Girard",
            "Lina Morel", "Arthur Vey", "Nadia Ker", "Simon Dufresne"
    };

    private static final String[] PHRASES = {
            "Une histoire ou la patience vaut mieux que la force.",
            "Le recit avance par petites touches, comme une maree.",
            "Un roman de formation traverse par un secret de famille.",
            "L'enquete remonte le fil d'une disparition ancienne.",
            "La science y rencontre le doute et l'ambition.",
            "Un monde imaginaire ou les cartes mentent.",
            "Une synthese claire, appuyee sur des archives.",
            "Des poemes brefs, presque des instantanes.",
            "Une aventure lue par les plus jeunes et les adultes.",
            "Le style est simple, les images restent."
    };

    private Generateur() {
    }

    public static String isbn(int index) {
        return String.format("978%010d", index);
    }

    public static List<Livre> livres(int nombre) {
        Random hasard = new Random(42);
        LocalDateTime base = LocalDateTime.of(2026, 1, 1, 0, 0);
        List<Livre> livres = new ArrayList<>(nombre);
        for (int i = 0; i < nombre; i++) {
            String titre = titre(hasard, i);
            String auteur = AUTEURS[hasard.nextInt(AUTEURS.length)];
            String genre = GENRES[hasard.nextInt(GENRES.length)];
            int annee = 1950 + hasard.nextInt(77);
            boolean disponible = hasard.nextInt(100) < 72;
            int emprunts = hasard.nextInt(500);
            String resume = "Auteur : " + auteur + ". Genre : " + genre
                    + ". Publication : " + annee + ". " + PHRASES[hasard.nextInt(PHRASES.length)];
            livres.add(new Livre(isbn(i), titre, auteur, genre, annee, disponible,
                    resume, emprunts, base.plusSeconds(i)));
        }
        return livres;
    }

    private static String titre(Random hasard, int index) {
        if (index == 42) {
            return "La mer au bout de la nuit";
        }
        String nom1;
        String article;
        if (hasard.nextBoolean()) {
            nom1 = NOMS_FEMININS[hasard.nextInt(NOMS_FEMININS.length)];
            article = "La";
        } else {
            nom1 = NOMS_MASCULINS[hasard.nextInt(NOMS_MASCULINS.length)];
            article = "Le";
        }
        String complement;
        String nom2;
        if (hasard.nextBoolean()) {
            nom2 = NOMS_FEMININS[hasard.nextInt(NOMS_FEMININS.length)];
            complement = "de la";
        } else {
            nom2 = NOMS_MASCULINS[hasard.nextInt(NOMS_MASCULINS.length)];
            complement = "du";
        }
        String titre = article + " " + nom1 + " " + complement + " " + nom2;
        if (hasard.nextInt(100) < 20) {
            titre += " - tome " + (1 + hasard.nextInt(5));
        }
        return titre;
    }

    public static List<Emprunt> emprunts(int nombre) {
        Random hasard = new Random(43);
        LocalDate base = LocalDate.of(2023, 1, 1);
        int jours = 1413;                       // du 1er janvier 2023 au 14 novembre 2026
        List<Emprunt> emprunts = new ArrayList<>(nombre);
        for (int i = 0; i < nombre; i++) {
            LocalDate date = base.plusDays(hasard.nextInt(jours));
            String membre = String.format("M%05d", 1 + hasard.nextInt(5000));
            int duree = 7 * (1 + hasard.nextInt(4));
            emprunts.add(new Emprunt(isbn(hasard.nextInt(200_000)), date, membre, duree));
        }
        return emprunts;
    }
}
