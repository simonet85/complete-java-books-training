package fr.exemple.algorithmes;

import java.util.Objects;

/**
 * Tableau redimensionnable : la même idée qu'ArrayList, en version lisible.
 * L'accès par indice est constant ; l'insertion en tête déplace tous les éléments.
 */
public final class TableauDynamique<T> {
    private Object[] cases;
    private int taille;

    public TableauDynamique() {
        this(8);
    }

    public TableauDynamique(int capaciteInitiale) {
        if (capaciteInitiale < 1) {
            throw new IllegalArgumentException("capacité initiale positive attendue");
        }
        cases = new Object[capaciteInitiale];
    }

    public void ajouter(T valeur) {
        if (taille == cases.length) {
            agrandir();
        }
        cases[taille++] = valeur;
    }

    private void agrandir() {
        Object[] plusGrand = new Object[cases.length * 2];
        System.arraycopy(cases, 0, plusGrand, 0, taille);
        cases = plusGrand;
    }

    @SuppressWarnings("unchecked")
    public T obtenir(int indice) {
        verifier(indice);
        return (T) cases[indice];
    }

    public void modifier(int indice, T valeur) {
        verifier(indice);
        cases[indice] = valeur;
    }

    @SuppressWarnings("unchecked")
    public T supprimer(int indice) {
        verifier(indice);
        T ancienne = (T) cases[indice];
        System.arraycopy(cases, indice + 1, cases, indice, taille - indice - 1);
        cases[--taille] = null;
        return ancienne;
    }

    public boolean contient(T valeur) {
        for (int i = 0; i < taille; i++) {
            if (Objects.equals(cases[i], valeur)) {
                return true;
            }
        }
        return false;
    }

    public int taille() {
        return taille;
    }

    public int capacite() {
        return cases.length;
    }

    private void verifier(int indice) {
        if (indice < 0 || indice >= taille) {
            throw new IndexOutOfBoundsException("indice " + indice + ", taille " + taille);
        }
    }

    @Override
    public String toString() {
        StringBuilder texte = new StringBuilder("[");
        for (int i = 0; i < taille; i++) {
            if (i > 0) {
                texte.append(", ");
            }
            texte.append(cases[i]);
        }
        return texte.append("]").toString();
    }
}
