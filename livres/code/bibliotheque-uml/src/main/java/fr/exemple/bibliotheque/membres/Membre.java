package fr.exemple.bibliotheque.membres;

import java.time.LocalDate;

/** Archétype « rôle » (jaune) : la façon dont une personne participe à la bibliothèque. */
public class Membre {

    private final String numeroCarte;
    private final Personne personne;
    private final LocalDate adhesion;

    public Membre(String numeroCarte, Personne personne, LocalDate adhesion) {
        this.numeroCarte = numeroCarte;
        this.personne = personne;
        this.adhesion = adhesion;
    }

    public String numeroCarte() {
        return numeroCarte;
    }

    public Personne personne() {
        return personne;
    }

    public LocalDate adhesion() {
        return adhesion;
    }
}
