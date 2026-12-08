package fr.exemple.bibliotheque.adaptateurs.jdbc;

import fr.exemple.bibliotheque.application.port.sortie.UniteDeTravail;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Supplier;

public final class UniteDeTravailJdbc implements UniteDeTravail {

    private final Connection connexion;

    public UniteDeTravailJdbc(Connection connexion) {
        this.connexion = connexion;
    }

    @Override
    public <T> T executer(Supplier<T> travail) {
        try {
            boolean auto = connexion.getAutoCommit();
            connexion.setAutoCommit(false);
            try {
                T resultat = travail.get();
                connexion.commit();
                return resultat;
            } catch (RuntimeException e) {
                connexion.rollback();
                throw e;
            } finally {
                connexion.setAutoCommit(auto);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("transaction impossible", e);
        }
    }
}
