package fr.exemple.bibliotheque;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;

/**
 * Chaque test repart du schéma et des données du tome SQL, dans la base Oracle du livre
 * (conteneur biblio-oracle, port 1522). Une seule EntityManagerFactory pour tous les tests.
 */
public abstract class BaseDeTest {

    protected static final String URL = "jdbc:oracle:thin:@//localhost:1522/XEPDB1";
    protected static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 10);
    protected static final Clock HORLOGE =
            Clock.fixed(AUJOURDHUI.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());

    private static EntityManagerFactory emf;

    @BeforeEach
    void remettreLaBaseAZero() throws SQLException {
        try (Connection c = DriverManager.getConnection(URL, "biblio", "biblio");
             Statement s = c.createStatement()) {
            s.execute("""
                    BEGIN
                      FOR o IN (SELECT object_name, object_type FROM user_objects
                                WHERE object_type IN ('VIEW', 'PROCEDURE', 'FUNCTION', 'SEQUENCE')
                                  AND object_name NOT LIKE 'ISEQ$$%') LOOP
                        EXECUTE IMMEDIATE 'DROP ' || o.object_type || ' ' || o.object_name;
                      END LOOP;
                      FOR t IN (SELECT table_name FROM user_tables) LOOP
                        EXECUTE IMMEDIATE 'DROP TABLE ' || t.table_name || ' CASCADE CONSTRAINTS PURGE';
                      END LOOP;
                    END;""");
            for (String instruction : instructions("schema.sql")) {
                s.execute(instruction);
            }
            for (String instruction : instructions("donnees.sql")) {
                s.execute(instruction);
            }
            for (String instruction : instructions("ajouts-jpa.sql")) {
                s.execute(instruction);
            }
            for (String bloc : blocsSupplementaires()) {
                s.execute(bloc);
            }
        }
        JournalSql.vider();
    }

    /** Objets SQL à créer en plus pour une classe de test (vue, procédure...). */
    protected List<String> blocsSupplementaires() {
        return List.of();
    }

    protected static synchronized EntityManagerFactory emf() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory("bibliotheque",
                    Map.of("hibernate.session_factory.statement_inspector", JournalSql.class.getName()));
        }
        return emf;
    }

    /** La cause première d'une exception : souvent l'erreur Oracle (ORA-xxxxx). */
    protected static Throwable racine(Throwable t) {
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t;
    }

    /** Nombre de requêtes notées par JournalSql qui commencent par ce mot (select, insert...). */
    protected static long nombreDe(String motCle) {
        return JournalSql.requetes().stream()
                .filter(sql -> sql.strip().toLowerCase().startsWith(motCle))
                .count();
    }

    /** Découpe un script SQL*Plus simple : une instruction par « ; » en fin de ligne. */
    static List<String> instructions(String ressource) {
        List<String> resultat = new ArrayList<>();
        StringBuilder courante = new StringBuilder();
        for (String ligne : lire(ressource).split("\\R")) {
            String l = ligne.strip();
            if (l.isEmpty() || l.startsWith("--") || l.toUpperCase().startsWith("SET ")) {
                continue;
            }
            courante.append(ligne).append('\n');
            if (l.endsWith(";")) {
                String instruction = courante.toString().strip();
                resultat.add(instruction.substring(0, instruction.length() - 1));
                courante.setLength(0);
            }
        }
        return resultat;
    }

    /** Découpe un script de blocs PL/SQL : un bloc par ligne « / ». */
    protected static List<String> blocs(String ressource) {
        List<String> resultat = new ArrayList<>();
        StringBuilder courant = new StringBuilder();
        for (String ligne : lire(ressource).split("\\R")) {
            if (ligne.strip().equals("/")) {
                resultat.add(courant.toString().strip());
                courant.setLength(0);
            } else {
                courant.append(ligne).append('\n');
            }
        }
        return resultat;
    }

    private static String lire(String ressource) {
        try (InputStream in = BaseDeTest.class.getClassLoader().getResourceAsStream(ressource)) {
            if (in == null) {
                throw new IllegalStateException("ressource introuvable : " + ressource);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
