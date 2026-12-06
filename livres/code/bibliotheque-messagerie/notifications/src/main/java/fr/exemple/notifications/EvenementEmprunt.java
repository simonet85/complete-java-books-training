package fr.exemple.notifications;

import java.time.LocalDate;

/**
 * Le message lu dans Kafka, tel que cette application le comprend.
 * C'est une copie, pas la classe de la bibliothèque : les deux applications ne partagent
 * que le format JSON (les noms des champs), pas de code.
 */
public record EvenementEmprunt(String type, Long idEmprunt, Long idMembre, String isbn, String titre,
                               LocalDate date, long joursDeRetard) { }
