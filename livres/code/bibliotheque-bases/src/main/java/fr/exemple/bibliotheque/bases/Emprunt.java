package fr.exemple.bibliotheque.bases;

import java.time.LocalDate;

/** Un emprunt, charge dans la table partitionnee d'Oracle. */
public record Emprunt(String isbn, LocalDate dateEmprunt, String membre, int dureeJours) {
}
