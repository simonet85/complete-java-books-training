package fr.exemple.bibliotheque.application.port.sortie;

import java.time.LocalDate;

@FunctionalInterface
public interface Horloge {

    LocalDate aujourdhui();
}
