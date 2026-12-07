import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Le catalogue de la bibliothèque, en un seul fichier Java 17 et sans bibliothèque :
 * un petit serveur web qui sert le fichier des livres. C'est l'application que le livre
 * installe, lance, surveille et déploie sur Linux.
 *
 *   GET /sante   « ok », et la version
 *   GET /livres  le contenu du fichier des livres
 *   GET /entetes les en-têtes de la requête, un par ligne (ajouté pour le tome Réseaux)
 *
 * Réglages par variables d'environnement : CATALOGUE_PORT (8080 par défaut) et
 * CATALOGUE_DONNEES (livres.csv par défaut).
 */
public class Catalogue {

    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("CATALOGUE_PORT", "8080"));
        Path donnees = Path.of(System.getenv().getOrDefault("CATALOGUE_DONNEES", "livres.csv"));
        String version = version();

        HttpServer serveur = HttpServer.create(new InetSocketAddress(port), 0);
        serveur.createContext("/sante", e -> repondre(e, 200, "ok, version " + version + "\n"));
        serveur.createContext("/livres", e -> {
            if (!Files.isReadable(donnees)) {
                repondre(e, 500, "fichier illisible : " + donnees.toAbsolutePath() + "\n");
                return;
            }
            List<String> lignes = Files.readAllLines(donnees, StandardCharsets.UTF_8);
            repondre(e, 200, String.join("\n", lignes) + "\n");
        });
        serveur.createContext("/entetes", e -> {
            StringBuilder texte = new StringBuilder();
            e.getRequestHeaders().forEach((nom, valeurs) ->
                    texte.append(nom).append(": ").append(String.join(", ", valeurs)).append("\n"));
            repondre(e, 200, texte.toString());
        });
        serveur.createContext("/", e -> repondre(e, 404, "inconnu : " + e.getRequestURI() + "\n"));

        // Exécuté quand on demande l'arrêt (signal TERM, Ctrl+C) ; jamais après un KILL.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            journal("arrêt propre demandé : le serveur s'arrête");
            serveur.stop(0);
        }));
        serveur.start();
        journal("catalogue " + version + " démarré sur le port " + port + ", données : " + donnees.toAbsolutePath()
                + ", processus " + ProcessHandle.current().pid());
    }

    private static void repondre(HttpExchange e, int statut, String texte) throws IOException {
        byte[] corps = texte.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        e.sendResponseHeaders(statut, corps.length);
        try (OutputStream sortie = e.getResponseBody()) {
            sortie.write(corps);
        }
        journal(e.getRequestMethod() + " " + e.getRequestURI() + " " + statut);
    }

    private static void journal(String message) {
        System.out.println(LocalDateTime.now().format(HEURE) + " " + message);
    }

    /** La version est rangée dans le JAR, à côté des classes (fichier version.txt). */
    private static String version() throws IOException {
        try (InputStream in = Catalogue.class.getResourceAsStream("/version.txt")) {
            return in == null ? "inconnue" : new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
        }
    }
}
