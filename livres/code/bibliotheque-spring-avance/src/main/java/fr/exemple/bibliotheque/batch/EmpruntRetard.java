package fr.exemple.bibliotheque.batch;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmpruntRetard(long id, String isbn, String membreId, LocalDate debut, LocalDate finPrevue) {
}
