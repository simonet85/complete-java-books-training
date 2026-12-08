package fr.exemple.resilience;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Le service des adhérents, réduit à un serveur HTTP local. Chaque identifiant a un scénario
 * fixe : succès, panne, lenteur, deux pannes puis succès, panne permanente, inconnu.
 */
public final class StubAdherents implements AutoCloseable {

    public static final int PORT = 8095;

    private static final ObjectMapper JSON = new ObjectMapper();

    private final HttpServer serveur;
    private final ExecutorService executeur;
    private final Map<String, AtomicInteger> appels = new ConcurrentHashMap<>();

    private StubAdherents(HttpServer serveur, ExecutorService executeur) {
        this.serveur = serveur;
        this.executeur = executeur;
    }

    public static StubAdherents demarrer() throws IOException {
        return demarrer(PORT);
    }

    public static StubAdherents demarrer(int port) throws IOException {
        HttpServer serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        ExecutorService executeur = Executors.newFixedThreadPool(8);
        StubAdherents stub = new StubAdherents(serveur, executeur);
        serveur.createContext("/adherents/", stub::adherent);
        serveur.createContext("/etat", stub::etat);
        serveur.createContext("/reinitialiser", stub::reinitialiser);
        serveur.setExecutor(executeur);
        serveur.start();
        return stub;
    }

    public int port() {
        return serveur.getAddress().getPort();
    }

    public int appels(String adherent) {
        AtomicInteger n = appels.get(adherent);
        return n == null ? 0 : n.get();
    }

    public void reinitialiserCompteurs() {
        appels.clear();
    }

    private void adherent(HttpExchange e) throws IOException {
        String id = e.getRequestURI().getPath().substring("/adherents/".length());
        int n = appels.computeIfAbsent(id, k -> new AtomicInteger()).incrementAndGet();
        switch (id) {
            case "A-001" -> repondre(e, 200, adherentJson(id, "Alice Martin", true));
            case "A-002" -> repondre(e, 500, "{\"erreur\":\"panne interne\"}");
            case "A-003" -> {
                dormir(800);
                repondre(e, 200, adherentJson(id, "Bruno Petit", true));
            }
            case "A-004" -> {
                if (n <= 2) {
                    repondre(e, 503, "{\"erreur\":\"demarrage en cours\"}");
                } else {
                    repondre(e, 200, adherentJson(id, "Claire Dubois", true));
                }
            }
            case "A-005" -> repondre(e, 503, "{\"erreur\":\"service indisponible\"}");
            default -> repondre(e, 404, "{\"erreur\":\"adherent inconnu\"}");
        }
    }

    private void etat(HttpExchange e) throws IOException {
        StringBuilder json = new StringBuilder("{");
        appels.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entree -> {
            if (json.length() > 1) {
                json.append(',');
            }
            json.append('"').append(entree.getKey()).append("\":").append(entree.getValue().get());
        });
        json.append('}');
        repondre(e, 200, json.toString());
    }

    private void reinitialiser(HttpExchange e) throws IOException {
        reinitialiserCompteurs();
        repondre(e, 200, "{\"etat\":\"reinitialise\"}");
    }

    private static String adherentJson(String id, String nom, boolean actif) {
        try {
            return JSON.writeValueAsString(Map.of("id", id, "nom", nom, "actif", actif));
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void dormir(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private static void repondre(HttpExchange e, int statut, String corps) throws IOException {
        byte[] octets = corps.getBytes(StandardCharsets.UTF_8);
        e.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        e.sendResponseHeaders(statut, octets.length);
        try (OutputStream sortie = e.getResponseBody()) {
            sortie.write(octets);
        }
    }

    @Override
    public void close() {
        serveur.stop(0);
        executeur.shutdownNow();
    }

    public static void main(String[] args) throws Exception {
        StubAdherents stub = demarrer();
        System.out.printf("stub des adherents sur http://localhost:%d (A-001 a A-006)%n", stub.port());
        Thread.currentThread().join();
    }
}
