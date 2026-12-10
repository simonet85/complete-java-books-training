package fr.exemple.bibliotheque.domaine;

/** Categorie d'un livre ; chaque categorie porte sa duree de pret. */
public enum Categorie {

    ROMAN(21),
    ESSAI(14),
    BD(7);

    private final int dureePretJours;

    Categorie(int dureePretJours) {
        this.dureePretJours = dureePretJours;
    }

    public int dureePretJours() {
        return dureePretJours;
    }
}
