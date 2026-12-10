package fr.exemple.bibliotheque.patterns.evenements;

import java.time.LocalDate;

public record RetardConstate(String idEmprunt, String isbn, String idMembre,
                             long joursRetard, LocalDate date)
        implements EvenementEmprunt {
}
