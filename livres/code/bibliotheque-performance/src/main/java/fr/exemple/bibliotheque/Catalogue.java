package fr.exemple.bibliotheque;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * Un catalogue volontairement simple : deux recherches comparables, l'une linéaire,
 * l'autre indexée. Le jeu de données est déterministe pour que les mesures se répètent.
 */
public final class Catalogue {

    private static final int RESULTATS_MAX = 20;
    private static final Pattern DIACRITIQUES = Pattern.compile("\\p{M}+");
    private static final String[] THEMES = {
            "Mémoire", "Algorithmes", "Réseaux", "Données", "Sécurité",
            "Architecture", "Java", "Performance", "Systèmes", "Cloud",
            "Tests", "Design", "Concurrence", "API", "Web",
            "Bases", "Services", "Modèles", "Langages", "Compilation"
    };

    private final List<Livre> livres;
    private final Map<String, Livre> parIsbn;
    private final NavigableMap<String, List<Livre>> parTitreNormalise;
    private final long constructionNanos;

    private Catalogue(List<Livre> livres, Map<String, Livre> parIsbn,
                      NavigableMap<String, List<Livre>> parTitreNormalise, long constructionNanos) {
        this.livres = Collections.unmodifiableList(livres);
        this.parIsbn = parIsbn;
        this.parTitreNormalise = parTitreNormalise;
        this.constructionNanos = constructionNanos;
    }

    public static Catalogue creer(int taille) {
        long debut = System.nanoTime();
        List<Livre> livres = new ArrayList<>(taille);
        Map<String, Livre> parIsbn = new HashMap<>(taille * 2);
        NavigableMap<String, List<Livre>> parTitre = new TreeMap<>();
        for (int i = 0; i < taille; i++) {
            String theme = THEMES[i % THEMES.length];
            String titre = theme + " appliqué " + String.format("%05d", i);
            Livre livre = new Livre(isbn(i), titre, "Auteur " + (i % 500), 2000 + i % 25);
            livres.add(livre);
            parIsbn.put(livre.isbn(), livre);
            parTitre.computeIfAbsent(normaliser(titre), cle -> new ArrayList<>()).add(livre);
        }
        long construction = System.nanoTime() - debut;
        return new Catalogue(livres, parIsbn, parTitre, construction);
    }

    public static String isbn(int numero) {
        return String.format("978%010d", numero);
    }

    static String normaliser(String texte) {
        String sansAccents = Normalizer.normalize(texte, Normalizer.Form.NFD);
        return DIACRITIQUES.matcher(sansAccents).replaceAll("").toLowerCase(Locale.ROOT);
    }

    public List<Livre> livres() {
        return livres;
    }

    public int taille() {
        return livres.size();
    }

    public int clesIndex() {
        return parTitreNormalise.size();
    }

    public long constructionNanos() {
        return constructionNanos;
    }

    public Livre trouverLent(String isbn) {
        for (Livre livre : livres) {
            if (livre.isbn().equals(isbn)) {
                return livre;
            }
        }
        return null;
    }

    public Livre trouverRapide(String isbn) {
        return parIsbn.get(isbn);
    }

    public Recherche rechercherLent(String requete) {
        String prefixe = normaliser(requete);
        List<Livre> trouves = new ArrayList<>(RESULTATS_MAX);
        int total = 0;
        for (Livre livre : livres) {
            if (normaliser(livre.titre()).startsWith(prefixe)) {
                total++;
                if (trouves.size() < RESULTATS_MAX) {
                    trouves.add(livre);
                }
            }
        }
        return new Recherche(total, trouves);
    }

    public Recherche rechercherIndexe(String requete) {
        String prefixe = normaliser(requete);
        List<Livre> trouves = new ArrayList<>(RESULTATS_MAX);
        int total = 0;
        for (List<Livre> groupe : parTitreNormalise.subMap(prefixe, true, prefixe + '\uffff', false).values()) {
            total += groupe.size();
            for (Livre livre : groupe) {
                if (trouves.size() < RESULTATS_MAX) {
                    trouves.add(livre);
                }
            }
        }
        return new Recherche(total, trouves);
    }
}
