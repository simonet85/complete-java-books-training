package fr.exemple.bibliotheque.application.port.sortie;

import java.util.function.Supplier;

@FunctionalInterface
public interface UniteDeTravail {

    <T> T executer(Supplier<T> travail);
}
