package fr.exemple.bibliotheque.patterns.evenements;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LivreRendu(String idEmprunt, String isbn, String idMembre,
                         LocalDate date, BigDecimal penalite)
        implements EvenementEmprunt {
}
