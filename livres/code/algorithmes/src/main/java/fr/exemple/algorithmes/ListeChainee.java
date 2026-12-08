package fr.exemple.algorithmes;

import java.util.Objects;

/** Liste simplement chaînée : insertion en tête en temps constant, parcours obligatoire pour atteindre le milieu. */
public final class ListeChainee<T> {
    private static final class Maillon<E> {
        private final E valeur;
        private Maillon<E> suivant;

        private Maillon(E valeur, Maillon<E> suivant) {
            this.valeur = valeur;
            this.suivant = suivant;
        }
    }

    private Maillon<T> tete;
    private Maillon<T> queue;
    private int taille;

    public void ajouterEnTete(T valeur) {
        tete = new Maillon<>(valeur, tete);
        if (queue == null) {
            queue = tete;
        }
        taille++;
    }

    public void ajouterEnQueue(T valeur) {
        Maillon<T> maillon = new Maillon<>(valeur, null);
        if (tete == null) {
            tete = maillon;
        } else {
            queue.suivant = maillon;
        }
        queue = maillon;
        taille++;
    }

    public T obtenir(int indice) {
        verifier(indice);
        Maillon<T> courant = tete;
        for (int i = 0; i < indice; i++) {
            courant = courant.suivant;
        }
        return courant.valeur;
    }

    public T supprimerEnTete() {
        if (tete == null) {
            throw new IllegalStateException("liste vide");
        }
        T valeur = tete.valeur;
        tete = tete.suivant;
        if (tete == null) {
            queue = null;
        }
        taille--;
        return valeur;
    }

    public boolean contient(T valeur) {
        for (Maillon<T> courant = tete; courant != null; courant = courant.suivant) {
            if (Objects.equals(courant.valeur, valeur)) {
                return true;
            }
        }
        return false;
    }

    public int taille() {
        return taille;
    }

    private void verifier(int indice) {
        if (indice < 0 || indice >= taille) {
            throw new IndexOutOfBoundsException("indice " + indice + ", taille " + taille);
        }
    }

    @Override
    public String toString() {
        StringBuilder texte = new StringBuilder("[");
        for (Maillon<T> courant = tete; courant != null; courant = courant.suivant) {
            if (courant != tete) {
                texte.append(", ");
            }
            texte.append(courant.valeur);
        }
        return texte.append("]").toString();
    }
}
