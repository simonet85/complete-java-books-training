package bibliotheque.contrat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;

/** Un service HTTP minuscule, sans cadre : GET /livres/{isbn} rend un livre ou 404. */
public class ServeurBibliotheque implements AutoCloseable {

    private final HttpServer serveur;
    private final Map<String, LivreVu> livres;
    private final ObjectMapper json = new ObjectMapper();

    public ServeurBibliotheque(int port, Map<String, LivreVu> livres) throws IOException {
        this.livres = new LinkedHashMap<>(livres);
        this.serveur = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        this.serveur.createContext("/livres/", this::servirLivre);
        this.serveur.setExecutor(Executors.newFixedThreadPool(2));
    }

    public static Map<String, LivreVu> catalogueStandard() {
        Map<String, LivreVu> catalogue = new LinkedHashMap<>();
        catalogue.put("111", new LivreVu("111", "Germinal", "Zola", true));
        catalogue.put("222", new LivreVu("222", "Candide", "Voltaire", true));
        catalogue.put("333", new LivreVu("333", "Nana", "Zola", false));
        return catalogue;
    }

    public void demarrer() {
        serveur.start();
    }

    public int port() {
        return serveur.getAddress().getPort();
    }

    private void servirLivre(HttpExchange echange) throws IOException {
        if (!"GET".equals(echange.getRequestMethod())) {
            echange.sendResponseHeaders(405, -1);
            echange.close();
            return;
        }
        String chemin = echange.getRequestURI().getPath();
        String isbn = URLDecoder.decode(chemin.substring("/livres/".length()), StandardCharsets.UTF_8);
        LivreVu livre = livres.get(isbn);
        if (livre == null) {
            envoyer(echange, 404, Map.of("erreur", "aucun livre avec l'ISBN " + isbn));
        } else {
            envoyer(echange, 200, livre);
        }
    }

    private void envoyer(HttpExchange echange, int statut, Object corps) throws IOException {
        byte[] octets = json.writeValueAsBytes(corps);
        echange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        echange.sendResponseHeaders(statut, octets.length);
        try (OutputStream sortie = echange.getResponseBody()) {
            sortie.write(octets);
        }
    }

    @Override
    public void close() {
        serveur.stop(0);
    }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8095;
        try (ServeurBibliotheque serveur = new ServeurBibliotheque(port, catalogueStandard())) {
            serveur.demarrer();
            System.out.println("service démarré sur http://127.0.0.1:" + serveur.port() + "/livres/111");
            new CountDownLatch(1).await();
        }
    }
}
