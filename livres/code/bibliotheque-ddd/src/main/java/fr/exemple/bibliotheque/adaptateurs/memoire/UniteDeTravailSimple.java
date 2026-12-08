package fr.exemple.bibliotheque.adaptateurs.memoire;

import fr.exemple.bibliotheque.application.port.sortie.UniteDeTravail;

import java.util.function.Supplier;

public final class UniteDeTravailSimple implements UniteDeTravail {

    @Override
    public <T> T executer(Supplier<T> travail) {
        return travail.get();
    }
}
