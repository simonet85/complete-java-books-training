package fr.exemple.bibliotheque;

import java.time.LocalDate;

/** Un livre prêté à un membre. */
public record Emprunt(Livre livre, String membre, LocalDate debut) {
}
