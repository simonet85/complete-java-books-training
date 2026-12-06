package fr.exemple.bibliotheque.web;

import fr.exemple.bibliotheque.catalogue.Isbn;

/** Une ligne du tableau du catalogue : un record rempli par une requête, pas une entité. */
public record LigneCatalogue(Long id, Isbn isbn, String titre, String auteur, String genre,
                             Integer annee, int exemplaires) {
}
