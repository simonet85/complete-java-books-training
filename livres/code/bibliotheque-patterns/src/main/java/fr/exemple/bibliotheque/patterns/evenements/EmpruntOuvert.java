package fr.exemple.bibliotheque.patterns.evenements;

import java.time.LocalDate;

public record EmpruntOuvert(String idEmprunt, String isbn, String idMembre, LocalDate date)
        implements EvenementEmprunt {
}
