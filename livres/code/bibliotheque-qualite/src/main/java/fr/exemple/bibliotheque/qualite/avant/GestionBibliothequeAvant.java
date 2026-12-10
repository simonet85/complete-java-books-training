package fr.exemple.bibliotheque.qualite.avant;

import java.io.*;
import java.util.*;

/**
 * Version historique de la gestion de la bibliotheque, gardee pour mesurer
 * la dette avant refactoring. Elle fonctionne sur le chemin nominal, mais
 * accumule les defauts que les outils des chapitres suivants revelent.
 */
public class GestionBibliothequeAvant {

    public static final String MOT_DE_PASSE = "biblio-secret";
    public static List<LivreAvant> catalogue = new ArrayList<>();
    public static final int DUREE = 21;
    private static int compteur = 0;
    private String inutilise = "personne ne lit ce champ";

    public void ajouter(String isbn, String titre, String auteur, int annee, String categorie) {
        int n = isbn == null ? 0 : isbn.trim().length(), total = 0;
        String code = isbn == null ? "" : isbn.trim();
        if (n != 13) { throw new IllegalArgumentException("L'ISBN doit faire 13 caracteres"); }
        if (code.startsWith("97") == false) throw new IllegalArgumentException("L'ISBN doit commencer par 97");
        if (titre == null || titre.trim().isEmpty()) { throw new IllegalArgumentException("titre absent"); }
        if (auteur == null || auteur.trim().isEmpty()) { throw new IllegalArgumentException("auteur absent"); }
        if (annee < 1450 || annee > 2100) { throw new IllegalArgumentException("annee hors bornes"); }
        if (categorie == null) { throw new IllegalArgumentException("categorie absente"); }
        if (categorie.equals("roman") == false && categorie.equals("essai") == false && categorie.equals("bd") == false) { throw new IllegalArgumentException("categorie inconnue"); }
        for (LivreAvant livre : catalogue) {
            if (livre.isbn.equals(code)) { throw new IllegalArgumentException("Livre deja present"); }
        }
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            if (c < '0' || c > '9') { throw new IllegalArgumentException("ISBN non numerique"); }
        }
        total = n + annee;
        catalogue.add(new LivreAvant(code, titre, auteur, annee));
        compteur = compteur + 1;
        System.out.println("ajout " + code + " " + titre + " de " + auteur + " en " + annee + " categorie " + categorie);
        if (titre.length() > 80) { System.out.println("titre tres long, a verifier : " + titre); }
        if (auteur.length() > 40) { System.out.println("auteur au nom long : " + auteur); }
        if (annee < 1900) { System.out.println("ouvrage ancien : " + annee); }
        if (categorie.equals("bd")) { System.out.println("rayon image"); }
        if (categorie.equals("essai")) { System.out.println("rayon philosophie"); }
        if (categorie.equals("roman")) { System.out.println("rayon litterature"); }
        if (compteur > 1000) { System.out.println("catalogue volumineux"); }
        if (total < 0) { System.out.println("impossible"); }
        if (n == 13 && total > 0) { System.out.println("fin de l'ajout"); }
        if (code.isEmpty()) { System.out.println("code vide"); }
        if (titre.isEmpty()) { System.out.println("titre vide"); }
    }

    public int dureePret(String categorie) {
        int jours = 0;
        switch (categorie) {
            case "roman":
                jours = 21;
                break;
            case "essai":
                jours = 14;
                break;
            case "bd":
                jours = 7;
                break;
        }
        return jours;
    }

    public double amende(int joursRetard) {
        double montant = 0;
        if (joursRetard > 0) {
            montant = joursRetard * 0.15;
        }
        if (montant > 15) {
            montant = 15;
        }
        return montant;
    }

    public String emprunter(String isbn, String membre, int joursRetard) {
        String titre = null;
        for (LivreAvant livre : catalogue) {
            if (livre.isbn.equals(isbn)) {
                titre = livre.titre;
            }
        }
        if (titre == null) {
            return null;
        }
        String libelle = "Emprunt de " + titre + " par " + membre;
        if (joursRetard > 0) {
            libelle = libelle + ", retard " + joursRetard + " jours, amende " + amende(joursRetard);
        }
        return libelle;
    }

    public String resume() {
        String texte = "";
        for (LivreAvant livre : catalogue) {
            texte = texte + livre.resume() + ";";
        }
        return texte;
    }

    public int longueurTitre(String isbn) {
        String titre = null;
        if (isbn != null) {
            titre = isbn;
        }
        return titre.length();
    }

    public String etiquettes() {
        StringBuilder texte = new StringBuilder();
        for (LivreAvant livre : catalogue) {
            if (livre.annee > 1900) {
                texte.append(livre.titre.toUpperCase());
                texte.append(" / ");
                texte.append(livre.auteur);
                texte.append(" / ");
                texte.append(livre.annee);
                texte.append('\n');
            }
        }
        return texte.toString();
    }

    public String etiquettesCompletes() {
        StringBuilder texte = new StringBuilder();
        for (LivreAvant livre : catalogue) {
            if (livre.annee > 1900) {
                texte.append(livre.titre.toUpperCase());
                texte.append(" / ");
                texte.append(livre.auteur);
                texte.append(" / ");
                texte.append(livre.annee);
                texte.append('\n');
            }
        }
        return texte.toString();
    }

    public String lire(String chemin) throws IOException {
        FileInputStream flux = new FileInputStream(chemin);
        byte[] tampon = new byte[1024];
        int lus = flux.read(tampon);
        return new String(tampon);
    }

    public void effacer(String chemin) {
        new File(chemin).delete();
    }

    public void avaler() {
        try {
            Integer.parseInt("pas un nombre");
        } catch (Exception e) {
        }
    }

    public String formater(int valeur) {
        return String.format("%d", "abc");
    }
}
