package fr.exemple.algorithmes.demo;

import fr.exemple.algorithmes.ArbreBinaireRecherche;
import fr.exemple.algorithmes.Compteur;
import fr.exemple.algorithmes.FileCirculaire;
import fr.exemple.algorithmes.GrapheListe;
import fr.exemple.algorithmes.ListeChainee;
import fr.exemple.algorithmes.PileTableau;
import fr.exemple.algorithmes.Recherche;
import fr.exemple.algorithmes.Recursivite;
import fr.exemple.algorithmes.TableHachage;
import fr.exemple.algorithmes.TableauDynamique;
import fr.exemple.algorithmes.TasMin;
import fr.exemple.algorithmes.Tris;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;

/** Les démonstrations du livre, une par sujet ; chaque script en exécute une. */
public final class Demonstrations {
    private Demonstrations() {
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        if (args.length == 0) {
            aide();
            return;
        }
        switch (args[0]) {
            case "aide" -> aide();
            case "tableau" -> tableau();
            case "liste" -> liste();
            case "pile" -> pile();
            case "file" -> file();
            case "hachage" -> hachage();
            case "arbre" -> arbre();
            case "tas" -> tas();
            case "graphe" -> graphe();
            case "tris" -> tris();
            case "recherche" -> recherche();
            case "recursion" -> recursion();
            default -> System.out.println("sujet inconnu : " + args[0] + " (essayez « aide »)");
        }
    }

    private static void aide() {
        System.out.println("Démonstrations du tome 19");
        System.out.println("  tableau    tableau redimensionnable");
        System.out.println("  liste      liste simplement chaînée");
        System.out.println("  pile       pile et parenthèses");
        System.out.println("  file       file circulaire");
        System.out.println("  hachage    table de hachage et collisions");
        System.out.println("  arbre      arbre binaire de recherche");
        System.out.println("  tas        tas binaire minimal");
        System.out.println("  graphe     BFS, DFS, tri topologique");
        System.out.println("  tris       insertion, fusion, rapide");
        System.out.println("  recherche  recherche linéaire et dichotomique");
        System.out.println("  recursion  factorielle et Fibonacci");
    }

    private static void tableau() {
        TableauDynamique<String> rayons = new TableauDynamique<>();
        System.out.println("capacité initiale : " + rayons.capacite());
        for (String rayon : List.of("romans", "essais", "poésie", "jeunesse", "bd")) {
            rayons.ajouter(rayon);
        }
        System.out.println("après 5 ajouts   : " + rayons + "  taille=" + rayons.taille()
                + " capacité=" + rayons.capacite());
        for (int i = 6; i <= 10; i++) {
            rayons.ajouter("rayon " + i);
        }
        System.out.println("après 10 ajouts  : taille=" + rayons.taille() + " capacité=" + rayons.capacite());
        System.out.println("obtenir(2)       : " + rayons.obtenir(2));
        rayons.modifier(0, "romans policiers");
        System.out.println("après modifier(0): " + rayons);
        System.out.println("supprimer(1)     : " + rayons.supprimer(1));
        System.out.println("contient(poésie) : " + rayons.contient("poésie"));
        System.out.println("contient(essais) : " + rayons.contient("essais"));
        System.out.println("état final       : " + rayons + "  taille=" + rayons.taille());
    }

    private static void liste() {
        ListeChainee<String> fileDeRetour = new ListeChainee<>();
        fileDeRetour.ajouterEnTete("Les Misérables");
        fileDeRetour.ajouterEnTete("Notre-Dame de Paris");
        fileDeRetour.ajouterEnQueue("Germinal");
        fileDeRetour.ajouterEnQueue("Voyage au bout de la nuit");
        System.out.println("liste            : " + fileDeRetour + "  taille=" + fileDeRetour.taille());
        System.out.println("obtenir(2)       : " + fileDeRetour.obtenir(2));
        System.out.println("contient(Germinal): " + fileDeRetour.contient("Germinal"));
        System.out.println("supprimerEnTete  : " + fileDeRetour.supprimerEnTete());
        System.out.println("liste            : " + fileDeRetour + "  taille=" + fileDeRetour.taille());
        System.out.println("accès au milieu  : parcours depuis la tête, pas d'indice direct");
    }

    private static void pile() {
        PileTableau<String> historique = new PileTableau<>();
        historique.empiler("catalogue");
        historique.empiler("fiche du livre");
        historique.empiler("formulaire d'emprunt");
        System.out.println("sommet           : " + historique.sommet());
        System.out.println("dépiler          : " + historique.depiler());
        System.out.println("sommet           : " + historique.sommet());
        System.out.println("taille           : " + historique.taille());
        for (String texte : List.of("((a+b)*c)", ")(a", "[a+(b)]", "((a)")) {
            System.out.println(texte + " -> " + (equilibre(texte) ? "équilibré" : "déséquilibré"));
        }
    }

    private static boolean equilibre(String texte) {
        PileTableau<Character> pile = new PileTableau<>();
        for (char c : texte.toCharArray()) {
            switch (c) {
                case '(', '[', '{' -> pile.empiler(c);
                case ')' -> {
                    if (pile.estVide() || pile.depiler() != '(') {
                        return false;
                    }
                }
                case ']' -> {
                    if (pile.estVide() || pile.depiler() != '[') {
                        return false;
                    }
                }
                case '}' -> {
                    if (pile.estVide() || pile.depiler() != '{') {
                        return false;
                    }
                }
                default -> {
                }
            }
        }
        return pile.estVide();
    }

    private static void file() {
        FileCirculaire<String> reservations = new FileCirculaire<>();
        System.out.println("capacité initiale : " + reservations.capacite());
        reservations.enfiler("Nadia");
        reservations.enfiler("Ibrahim");
        reservations.enfiler("Léa");
        reservations.enfiler("Marc");
        System.out.println("tête              : " + reservations.tete());
        System.out.println("défiler           : " + reservations.defiler());
        System.out.println("défiler           : " + reservations.defiler());
        reservations.enfiler("Sofia");
        reservations.enfiler("Paul");
        System.out.println("tête              : " + reservations.tete());
        System.out.println("taille            : " + reservations.taille() + " capacité=" + reservations.capacite());
        System.out.print("ordre de service  :");
        while (!reservations.estVide()) {
            System.out.print(" " + reservations.defiler());
        }
        System.out.println();
    }

    private static void hachage() {
        TableHachage<String, Integer> etageres = new TableHachage<>(16);
        for (int i = 0; i < 100; i++) {
            etageres.put("L-" + i, i);
        }
        System.out.println("100 clés, 16 seaux : taille=" + etageres.taille()
                + " collisions=" + etageres.collisions()
                + " plus longue chaîne=" + etageres.plusLongueChaine());
        System.out.println("L-42 -> " + etageres.obtenir("L-42"));
        System.out.println("L-100 -> " + etageres.obtenir("L-100"));

        TableHachage<String, Integer> genres = new TableHachage<>(8);
        for (String genre : List.of("roman", "essai", "roman", "poésie", "roman", "essai", "bd")) {
            Integer compte = genres.obtenir(genre);
            genres.put(genre, compte == null ? 1 : compte + 1);
        }
        System.out.println("genres : roman=" + genres.obtenir("roman")
                + " essai=" + genres.obtenir("essai")
                + " poésie=" + genres.obtenir("poésie")
                + " bd=" + genres.obtenir("bd"));
    }

    private static void arbre() {
        ArbreBinaireRecherche<Integer> arbre = new ArbreBinaireRecherche<>();
        for (int valeur : List.of(8, 3, 10, 1, 6, 14, 4, 7, 13)) {
            arbre.inserer(valeur);
        }
        System.out.println("parcours infixe   : " + arbre.parcoursInfixe());
        System.out.println("hauteur           : " + arbre.hauteur() + " (taille=" + arbre.taille() + ")");
        System.out.println("contient(6)       : " + arbre.contient(6));
        System.out.println("contient(9)       : " + arbre.contient(9));

        ArbreBinaireRecherche<Integer> trie = new ArbreBinaireRecherche<>();
        for (int i = 1; i <= 1000; i++) {
            trie.inserer(i);
        }
        System.out.println("1000 valeurs triées : hauteur=" + trie.hauteur());

        List<Integer> melange = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            melange.add(i);
        }
        Collections.shuffle(melange, new Random(42));
        ArbreBinaireRecherche<Integer> equilibre = new ArbreBinaireRecherche<>();
        for (int valeur : melange) {
            equilibre.inserer(valeur);
        }
        System.out.println("1000 valeurs mélangées : hauteur=" + equilibre.hauteur());
    }

    private static void tas() {
        TasMin tas = new TasMin();
        for (int valeur : List.of(7, 3, 9, 1, 5, 2)) {
            tas.ajouter(valeur);
            System.out.println("ajouter(" + valeur + ") -> sommet=" + tas.sommet());
        }
        System.out.print("extractions       :");
        while (!tas.estVide()) {
            System.out.print(" " + tas.extraireMin());
        }
        System.out.println();
    }

    private static void graphe() {
        GrapheListe graphe = new GrapheListe();
        graphe.ajouterArc("catalogue", "livres");
        graphe.ajouterArc("catalogue", "membres");
        graphe.ajouterArc("livres", "emprunts");
        graphe.ajouterArc("membres", "emprunts");
        graphe.ajouterArc("emprunts", "retards");
        graphe.ajouterArc("emprunts", "amendes");
        graphe.ajouterArc("retards", "amendes");
        System.out.println("sommets=" + graphe.nombreDeSommets() + " arcs=" + graphe.nombreDArcs());
        System.out.println("BFS depuis catalogue : " + graphe.bfs("catalogue"));
        System.out.println("DFS depuis catalogue : " + graphe.dfs("catalogue"));
        System.out.println("ordre topologique    : " + graphe.ordreTopologique().orElseThrow());

        graphe.ajouterArc("amendes", "livres");
        Optional<List<String>> impossible = graphe.ordreTopologique();
        System.out.println("après amendes -> livres : "
                + (impossible.isEmpty() ? "cycle détecté, aucun ordre" : impossible.get()));
    }

    private static void tris() {
        System.out.println("comparaisons sur des tableaux aléatoires (graine 42)");
        System.out.println("    n | insertion | sélection |    fusion |   rapide");
        for (int n : List.of(1000, 2000, 4000)) {
            int[] base = new Random(42).ints(n, 0, 1_000_000).toArray();
            System.out.printf(Locale.ROOT, "%5d | %9d | %9d | %9d | %8d%n",
                    n, mesure(base, "insertion"), mesure(base, "sélection"),
                    mesure(base, "fusion"), mesure(base, "rapide"));
        }
        int[] trie = new int[2000];
        for (int i = 0; i < trie.length; i++) {
            trie[i] = i;
        }
        System.out.println("tableau déjà trié, n=2000");
        System.out.printf(Locale.ROOT, "insertion=%d sélection=%d fusion=%d rapide=%d%n",
                mesure(trie, "insertion"), mesure(trie, "sélection"),
                mesure(trie, "fusion"), mesure(trie, "rapide"));
        System.out.println("le tri rapide choisit le dernier élément comme pivot :"
                + " un tableau trié le met dans son pire cas");
    }

    private static long mesure(int[] base, String algorithme) {
        int[] copie = base.clone();
        Compteur compteur = new Compteur();
        switch (algorithme) {
            case "insertion" -> Tris.insertion(copie, compteur);
            case "sélection" -> Tris.selection(copie, compteur);
            case "fusion" -> Tris.fusion(copie, compteur);
            case "rapide" -> Tris.rapide(copie, compteur);
            default -> throw new IllegalArgumentException(algorithme);
        }
        if (!Tris.estTrie(copie)) {
            throw new IllegalStateException("tri incorrect : " + algorithme);
        }
        return compteur.comparaisons();
    }

    private static void recherche() {
        int n = 1_000_000;
        int[] valeurs = new int[n];
        for (int i = 0; i < n; i++) {
            valeurs[i] = i;
        }
        Compteur lineaire = new Compteur();
        int indice = Recherche.lineaire(valeurs, n - 1, lineaire);
        Compteur binaire = new Compteur();
        int indice2 = Recherche.binaire(valeurs, n - 1, binaire);
        System.out.println("recherche de " + (n - 1) + " dans " + n + " valeurs");
        System.out.println("linéaire   : indice=" + indice + " comparaisons=" + lineaire.comparaisons());
        System.out.println("dichotomie : indice=" + indice2 + " comparaisons=" + binaire.comparaisons());
        Compteur absent = new Compteur();
        System.out.println("valeur absente : indice=" + Recherche.binaire(valeurs, n + 5, absent)
                + " comparaisons=" + absent.comparaisons());
    }

    private static void recursion() {
        System.out.println("factorielle(10)          : " + Recursivite.factorielle(10));
        Compteur naif = new Compteur();
        long resultat = Recursivite.fibonacciNaif(25, naif);
        System.out.println("Fibonacci(25) naïf       : " + resultat + " appels=" + naif.appels());
        Compteur memo = new Compteur();
        long resultat2 = Recursivite.fibonacciMemo(25, memo);
        System.out.println("Fibonacci(25) mémoïsé    : " + resultat2 + " appels=" + memo.appels());
        System.out.println("puissance(2, 30)         : " + Recursivite.puissance(2, 30));
    }
}
