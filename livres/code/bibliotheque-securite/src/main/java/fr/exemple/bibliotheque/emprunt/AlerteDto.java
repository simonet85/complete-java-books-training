package fr.exemple.bibliotheque.emprunt;

import java.time.LocalDate;

/** Une notification calculée à partir des prêts : elle n'est pas stockée. */
public record AlerteDto(String id, String niveau, String message, LocalDate date, String isbn) { }
