package fr.exemple.bibliotheque.charge;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import fr.exemple.bibliotheque.Catalogue;
import fr.exemple.bibliotheque.Livre;
import fr.exemple.bibliotheque.Recherche;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Petit serveur HTTP du JDK : assez pour mesurer la recherche et la charge,
 * sans framework dont le coût masquerait celui du catalogue.
 */
public final class ServeurBibliotheque {

    private static final int THREADS = 16;

    private ServeurBibliotheque() {
    }

    public static Serveur demarrer(int port, int tailleCatalogue) throws IOException {
        long debut = System.nanoTime();
        Catalogue catalogue = Catalogue.creer(tailleCatalogue);
        long constructionMs = (System.nanoTime() - debut) / 1_000_000;
        HttpServer http = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        ExecutorService executeur = Executors.newFixedThreadPool(THREADS);
        http.setExecutor(executeur);

        http.createContext("/sante", echange -> repondre(echange, 200, "{\"statut\":\"UP\"}"));
        http.createContext("/stats", echange -> repondre(echange, 200, stats(catalogue, constructionMs)));
        http.createContext("/recherche", echange -> recherche(echange, catalogue));
        http.start();
        return new Serveur(http, executeur, http.getAddress().getPort(),
                catalogue.taille(), catalogue.clesIndex(), constructionMs);
    }

    private static void recherche(HttpExchange echange, Catalogue catalogue) throws IOException {
        Map<String, String> parametres = parametres(echange.getRequestURI().getRawQuery());
        String mode = parametres.getOrDefault("mode", "lent").toLowerCase(Locale.ROOT);
        String requete = parametres.getOrDefault("q", "memoire");
        Recherche recherche = switch (mode) {
            case "lent" -> catalogue.rechercherLent(requete);
            case "indexe" -> catalogue.rechercherIndexe(requete);
            default -> null;
        };
        if (recherche == null) {
            repondre(echange, 400, "{\"erreur\":\"mode attendu : lent ou indexe\"}");
            return;
        }
        StringBuilder json = new StringBuilder(256);
        json.append("{\"total\":").append(recherche.total()).append(",\"resultats\":[");
        for (int i = 0; i < recherche.resultats().size(); i++) {
            Livre livre = recherche.resultats().get(i);
            if (i > 0) {
                json.append(',');
            }
            json.append("{\"isbn\":\"").append(livre.isbn())
                    .append("\",\"titre\":\"").append(livre.titre())
                    .append("\",\"auteur\":\"").append(livre.auteur())
                    .append("\",\"annee\":").append(livre.annee()).append('}');
        }
        json.append("]}");
        repondre(echange, 200, json.toString());
    }

    private static String stats(Catalogue catalogue, long constructionMs) {
        return "{\"livres\":" + catalogue.taille()
                + ",\"clesIndex\":" + catalogue.clesIndex()
                + ",\"constructionMs\":" + constructionMs + '}';
    }

    private static Map<String, String> parametres(String requeteBrute) {
        Map<String, String> valeurs = new java.util.HashMap<>();
        if (requeteBrute == null || requeteBrute.isBlank()) {
            return valeurs;
        }
        for (String morceau : requeteBrute.split("&")) {
            int egal = morceau.indexOf('=');
            String cle = egal < 0 ? morceau : morceau.substring(0, egal);
            String valeur = egal < 0 ? "" : morceau.substring(egal + 1);
            valeurs.put(URLDecoder.decode(cle, StandardCharsets.UTF_8),
                    URLDecoder.decode(valeur, StandardCharsets.UTF_8));
        }
        return valeurs;
    }

    private static void repondre(HttpExchange echange, int code, String corps) throws IOException {
        byte[] octets = corps.getBytes(StandardCharsets.UTF_8);
        echange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        echange.sendResponseHeaders(code, octets.length);
        try (OutputStream sortie = echange.getResponseBody()) {
            sortie.write(octets);
        } finally {
            echange.close();
        }
    }

    public record Serveur(HttpServer http, ExecutorService executeur, int port,
                          int tailleCatalogue, int clesIndex, long constructionMs)
            implements AutoCloseable {

        @Override
        public void close() {
            http.stop(0);
            executeur.shutdownNow();
        }
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8098;
        int taille = args.length > 1 ? Integer.parseInt(args[1]) : 20_000;
        Serveur serveur = demarrer(port, taille);
        Runtime.getRuntime().addShutdownHook(new Thread(serveur::close));
        System.out.printf("pret port=%d livres=%d cles_index=%d construction_ms=%d%n",
                serveur.port(), serveur.tailleCatalogue(), serveur.clesIndex(), serveur.constructionMs());
        System.out.flush();
    }
}
