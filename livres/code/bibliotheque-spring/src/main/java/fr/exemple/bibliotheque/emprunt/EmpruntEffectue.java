package fr.exemple.bibliotheque.emprunt;

/** Événement publié à chaque emprunt réussi : un simple record, sans annotation. */
public record EmpruntEffectue(String isbn, Long idMembre) { }
