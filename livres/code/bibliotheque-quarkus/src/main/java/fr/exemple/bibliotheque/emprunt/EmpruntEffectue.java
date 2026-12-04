package fr.exemple.bibliotheque.emprunt;

/** Événement CDI publié à chaque emprunt réussi. */
public record EmpruntEffectue(String isbn, Long idMembre) { }
