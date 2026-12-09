package fr.exemple.bibliotheque.bases;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** L'atelier de partitionnement : une table d'emprunts par annee. */
public final class Oracle implements AutoCloseable {

    private static final String CREATION = """
            CREATE TABLE emprunts (
              id           NUMBER GENERATED ALWAYS AS IDENTITY,
              isbn         VARCHAR2(13) NOT NULL,
              date_emprunt DATE        NOT NULL,
              membre       VARCHAR2(10) NOT NULL,
              duree_jours  NUMBER(3)   NOT NULL
            )
            PARTITION BY RANGE (date_emprunt) (
              PARTITION p2023 VALUES LESS THAN (DATE '2024-01-01'),
              PARTITION p2024 VALUES LESS THAN (DATE '2025-01-01'),
              PARTITION p2025 VALUES LESS THAN (DATE '2026-01-01'),
              PARTITION p2026 VALUES LESS THAN (DATE '2027-01-01'),
              PARTITION pmax  VALUES LESS THAN (MAXVALUE)
            )
            """;

    private final Connection connexion;

    public Oracle() throws SQLException {
        this.connexion = DriverManager.getConnection(
                Config.oracle(), Config.oracleUtilisateur(), Config.oracleMotDePasse());
    }

    public Connection connexion() {
        return connexion;
    }

    public long charger(int nombre) throws SQLException {
        try (Statement s = connexion.createStatement()) {
            try {
                s.execute("DROP TABLE emprunts PURGE");
            } catch (SQLException e) {
                if (e.getErrorCode() != 942) {
                    throw e;
                }
            }
            s.execute(CREATION);
        }
        List<Emprunt> emprunts = Generateur.emprunts(nombre);
        connexion.setAutoCommit(false);
        try (PreparedStatement ps = connexion.prepareStatement(
                "INSERT INTO emprunts (isbn, date_emprunt, membre, duree_jours) VALUES (?, ?, ?, ?)")) {
            int lot = 0;
            for (Emprunt e : emprunts) {
                ps.setString(1, e.isbn());
                ps.setObject(2, e.dateEmprunt());
                ps.setString(3, e.membre());
                ps.setInt(4, e.dureeJours());
                ps.addBatch();
                if (++lot == 1000) {
                    ps.executeBatch();
                    lot = 0;
                }
            }
            if (lot > 0) {
                ps.executeBatch();
            }
        }
        connexion.commit();
        connexion.setAutoCommit(true);
        return compter();
    }

    public long compter() throws SQLException {
        try (Statement s = connexion.createStatement();
             ResultSet rs = s.executeQuery("SELECT count(*) FROM emprunts")) {
            rs.next();
            return rs.getLong(1);
        }
    }

    @Override
    public void close() throws SQLException {
        connexion.close();
    }
}
