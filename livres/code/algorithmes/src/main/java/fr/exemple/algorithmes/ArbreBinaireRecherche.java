package fr.exemple.algorithmes;

import java.util.ArrayList;
import java.util.List;

/**
 * Arbre binaire de recherche non équilibré : les petites valeurs à gauche,
 * les grandes à droite. Un arbre construit dans l'ordre est une liste déguisée.
 */
public final class ArbreBinaireRecherche<T extends Comparable<T>> {
    private static final class Noeud<E> {
        private final E valeur;
        private Noeud<E> gauche;
        private Noeud<E> droit;

        private Noeud(E valeur) {
            this.valeur = valeur;
        }
    }

    private Noeud<T> racine;
    private int taille;

    public void inserer(T valeur) {
        if (racine == null) {
            racine = new Noeud<>(valeur);
            taille = 1;
            return;
        }
        Noeud<T> courant = racine;
        while (true) {
            int comparaison = valeur.compareTo(courant.valeur);
            if (comparaison == 0) {
                return;
            }
            if (comparaison < 0) {
                if (courant.gauche == null) {
                    courant.gauche = new Noeud<>(valeur);
                    taille++;
                    return;
                }
                courant = courant.gauche;
            } else {
                if (courant.droit == null) {
                    courant.droit = new Noeud<>(valeur);
                    taille++;
                    return;
                }
                courant = courant.droit;
            }
        }
    }

    public boolean contient(T valeur) {
        Noeud<T> courant = racine;
        while (courant != null) {
            int comparaison = valeur.compareTo(courant.valeur);
            if (comparaison == 0) {
                return true;
            }
            courant = comparaison < 0 ? courant.gauche : courant.droit;
        }
        return false;
    }

    public int hauteur() {
        return hauteur(racine);
    }

    private int hauteur(Noeud<T> noeud) {
        if (noeud == null) {
            return 0;
        }
        return 1 + Math.max(hauteur(noeud.gauche), hauteur(noeud.droit));
    }

    public List<T> parcoursInfixe() {
        List<T> valeurs = new ArrayList<>();
        parcoursInfixe(racine, valeurs);
        return valeurs;
    }

    private void parcoursInfixe(Noeud<T> noeud, List<T> valeurs) {
        if (noeud == null) {
            return;
        }
        parcoursInfixe(noeud.gauche, valeurs);
        valeurs.add(noeud.valeur);
        parcoursInfixe(noeud.droit, valeurs);
    }

    public int taille() {
        return taille;
    }
}
