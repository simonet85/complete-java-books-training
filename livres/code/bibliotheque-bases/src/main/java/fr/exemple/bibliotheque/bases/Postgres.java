package fr.exemple.bibliotheque.bases;

import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** La source de verite : PostgreSQL. */
public final class Postgres implements AutoCloseable {

    private static final String SCHEMA = """
            DROP TABLE IF EXISTS livres;
            CREATE TABLE livres (
              isbn       varchar(13) PRIMARY KEY,
              titre      text        NOT NULL,
              auteur     text        NOT NULL,
              genre      text        NOT NULL,
              annee      integer     NOT NULL,
              disponible boolean     NOT NULL,
              resume     text        NOT NULL,
              emprunts   integer     NOT NULL,
              cree_le    timestamp   NOT NULL
            );
            """;

    private final Connection connexion;

    public Postgres() throws SQLException {
        this.connexion = DriverManager.getConnection(
                Config.postgres(), Config.postgresUtilisateur(), Config.postgresMotDePasse());
        this.connexion.setAutoCommit(true);
    }

    public Connection connexion() {
        return connexion;
    }

    public long charger(int nombre) throws Exception {
        try (Statement s = connexion.createStatement()) {
            for (String instruction : SCHEMA.split(";")) {
                if (!instruction.isBlank()) {
                    s.execute(instruction);
                }
            }
        }
        Path csv = Path.of("target", "livres.csv");
        Files.createDirectories(csv.getParent());
        try (BufferedWriter out = Files.newBufferedWriter(csv, StandardCharsets.UTF_8)) {
            for (Livre livre : Generateur.livres(nombre)) {
                out.write(ligneCsv(livre));
                out.newLine();
            }
        }
        CopyManager copie = connexion.unwrap(PGConnection.class).getCopyAPI();
        try (BufferedReader in = Files.newBufferedReader(csv, StandardCharsets.UTF_8)) {
            copie.copyIn("COPY livres FROM STDIN WITH (FORMAT csv, ENCODING 'UTF8')", in);
        }
        try (Statement s = connexion.createStatement()) {
            s.execute("ANALYZE livres");
        }
        return compter();
    }

    private static String ligneCsv(Livre l) {
        return String.join(",",
                texte(l.isbn()), texte(l.titre()), texte(l.auteur()), texte(l.genre()),
                Integer.toString(l.annee()), Boolean.toString(l.disponible()),
                texte(l.resume()), Integer.toString(l.emprunts()),
                texte(Livre.FORMAT.format(l.creeLe())));
    }

    private static String texte(String v) {
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    public long compter() throws SQLException {
        try (Statement s = connexion.createStatement();
             ResultSet rs = s.executeQuery("SELECT count(*) FROM livres")) {
            rs.next();
            return rs.getLong(1);
        }
    }

    public Optional<Livre> parIsbn(String isbn) throws SQLException {
        try (PreparedStatement ps = connexion.prepareStatement(
                "SELECT * FROM livres WHERE isbn = ?")) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(Livre.depuis(rs)) : Optional.empty();
            }
        }
    }

    public List<Livre> apres(String dernierIsbn, int limite) throws SQLException {
        try (PreparedStatement ps = connexion.prepareStatement(
                "SELECT * FROM livres WHERE isbn > ? ORDER BY isbn LIMIT ?")) {
            ps.setString(1, dernierIsbn);
            ps.setInt(2, limite);
            List<Livre> livres = new ArrayList<>(limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    livres.add(Livre.depuis(rs));
                }
            }
            return livres;
        }
    }

    public int mettreAJourTitre(String isbn, String titre) throws SQLException {
        try (PreparedStatement ps = connexion.prepareStatement(
                "UPDATE livres SET titre = ? WHERE isbn = ?")) {
            ps.setString(1, titre);
            ps.setString(2, isbn);
            return ps.executeUpdate();
        }
    }

    @Override
    public void close() throws SQLException {
        connexion.close();
    }
}
