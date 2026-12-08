package fr.exemple.bibliotheque.adaptateurs.jdbc;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class ConnexionH2 {

    private ConnexionH2() {
    }

    public static Connection fichier(Path fichier) throws SQLException {
        String chemin = fichier.toAbsolutePath().toString().replace('\\', '/');
        return DriverManager.getConnection("jdbc:h2:file:" + chemin);
    }

    public static Connection memoire(String nom) throws SQLException {
        return DriverManager.getConnection("jdbc:h2:mem:" + nom + ";DB_CLOSE_DELAY=-1");
    }

    public static void creerSchema(Connection connexion) throws SQLException {
        try (Statement s = connexion.createStatement()) {
            s.execute("""
                    CREATE TABLE IF NOT EXISTS livre (
                        isbn VARCHAR(20) PRIMARY KEY,
                        titre VARCHAR(200) NOT NULL,
                        auteur VARCHAR(120) NOT NULL,
                        genre VARCHAR(80) NOT NULL,
                        exemplaires INT NOT NULL
                    )
                    """);
            s.execute("""
                    CREATE TABLE IF NOT EXISTS adherent (
                        id VARCHAR(10) PRIMARY KEY,
                        nom VARCHAR(120) NOT NULL,
                        email VARCHAR(160) NOT NULL,
                        formule VARCHAR(20) NOT NULL,
                        actif BOOLEAN NOT NULL
                    )
                    """);
            s.execute("""
                    CREATE TABLE IF NOT EXISTS emprunt (
                        id BIGINT PRIMARY KEY,
                        isbn VARCHAR(20) NOT NULL REFERENCES livre(isbn),
                        adherent_id VARCHAR(10) NOT NULL REFERENCES adherent(id),
                        numero INT NOT NULL,
                        debut DATE NOT NULL,
                        fin_prevue DATE NOT NULL,
                        retour DATE
                    )
                    """);
            s.execute("CREATE INDEX IF NOT EXISTS idx_emprunt_actif ON emprunt(isbn, retour)");
            s.execute("CREATE SEQUENCE IF NOT EXISTS emprunt_seq START WITH 1");
        }
    }
}
