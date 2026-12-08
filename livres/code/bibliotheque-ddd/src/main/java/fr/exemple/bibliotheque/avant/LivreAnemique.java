package fr.exemple.bibliotheque.avant;

/** Version anémique : le livre est un sac de champs, sans invariant. */
public record LivreAnemique(String isbn, String titre, String auteur, int exemplaires) {
}
