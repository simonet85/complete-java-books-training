package fr.exemple.bibliotheque;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.resource.jdbc.spi.StatementInspector;

/**
 * Note chaque requête SQL envoyée par Hibernate : les tests comptent les requêtes,
 * et certaines sont recopiées dans le dossier sorties/ pour le livre.
 */
public class JournalSql implements StatementInspector {

    private static final List<String> REQUETES = new ArrayList<>();

    @Override
    public String inspect(String sql) {
        synchronized (REQUETES) {
            REQUETES.add(sql);
        }
        return sql;
    }

    public static List<String> requetes() {
        synchronized (REQUETES) {
            return List.copyOf(REQUETES);
        }
    }

    public static void vider() {
        synchronized (REQUETES) {
            REQUETES.clear();
        }
    }

    /** Écrit les requêtes notées dans sorties/nom.txt, une par ligne. */
    public static void enregistrer(String nom) {
        try {
            Path fichier = Path.of("sorties", nom + ".txt");
            Files.createDirectories(fichier.getParent());
            Files.write(fichier, requetes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
