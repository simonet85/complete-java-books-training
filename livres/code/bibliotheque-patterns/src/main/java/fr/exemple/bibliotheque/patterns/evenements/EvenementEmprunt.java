package fr.exemple.bibliotheque.patterns.evenements;

/** Tout ce que le service publie après une opération sur un emprunt. */
public sealed interface EvenementEmprunt
        permits EmpruntOuvert, LivreRendu, RetardConstate {
}
